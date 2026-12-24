package com.quizzgame.shared.room.data

import com.quizzgame.core.coroutines.DispatcherProvider
import com.quizzgame.core.network.api.ApiWebSockets
import com.quizzgame.core.network.auth.CredentialUnavailableKind
import com.quizzgame.core.session.lifecycle.SessionState
import com.quizzgame.shared.room.data.admission.RoomAdmission
import com.quizzgame.shared.room.data.api.AcquiredRoom
import com.quizzgame.shared.room.data.dto.admission.CreateRoomResponse
import com.quizzgame.shared.room.data.dto.admission.JoinRoomResponse
import com.quizzgame.shared.room.data.dto.snapshot.SnapshotDto
import com.quizzgame.shared.room.data.mapper.toDomain
import com.quizzgame.shared.room.data.session.RoomSessionCoordinator
import com.quizzgame.shared.room.data.storage.RoomCredential
import com.quizzgame.shared.room.data.storage.RoomCredentialStore
import com.quizzgame.shared.room.data.storage.StoredRoom
import com.quizzgame.shared.room.data.stream.RoomStreamConnector
import com.quizzgame.shared.room.data.stream.RoomStreamDecoder
import com.quizzgame.shared.room.domain.entity.command.RoomCommand
import com.quizzgame.shared.room.domain.entity.result.RoomFailureReason
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.RoomId
import com.quizzgame.shared.room.domain.entity.session.RoomRole
import com.quizzgame.shared.room.domain.entity.session.RoomStreamState
import com.quizzgame.shared.room.domain.entity.session.gameSessionId
import com.quizzgame.shared.room.domain.repository.RoomAccountState
import com.quizzgame.shared.room.domain.repository.RoomGameRoom
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okhttp3.mockwebserver.MockResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalCoroutinesApi::class)
class RoomSessionCoordinatorTest {
    @Test
    fun anOldLobbyKeepsItsTerminalStateWhenAnotherRoomOpens() = runTest {
        RoomHttpFixture().use { http ->
            val fixture = Fixture(http, StandardTestDispatcher(testScheduler))
            val first = fixture.acquired(OWNER)
            fixture.coordinator.restore()
            fixture.coordinator.persist(first)
            val old = (fixture.coordinator.enterLobby(first.room.id) as RoomResult.Success).value

            fixture.account.value = SessionState.Guest
            runCurrent()
            val next = fixture.acquired(null)
            fixture.coordinator.persist(next)
            val current = (fixture.coordinator.enterLobby(next.room.id) as RoomResult.Success).value
            fixture.coordinator.exitLobby(old)

            assertEquals(
                RoomStreamState.Ended(first.room.id, RoomFailureReason.ACCOUNT_CHANGED),
                old.states.value,
            )
            assertEquals(RoomStreamState.Connecting, current.states.value)
            fixture.coordinator.exitLobby(current)
        }
    }

    @Test
    fun discardsCredentialsWhenTheAccountChangesDuringStorageWrite() = runTest {
        RoomHttpFixture().use { http ->
            val fixture = Fixture(http, StandardTestDispatcher(testScheduler))
            fixture.store.onSave = { fixture.account.value = SessionState.Guest }
            fixture.coordinator.restore()

            val result = fixture.coordinator.persist(fixture.acquired(OWNER)) as RoomResult.Failed

            assertEquals(RoomFailureReason.ACCOUNT_CHANGED, result.failure.reason)
            assertNull(fixture.store.saved)
            assertNull(fixture.coordinator.session.value)
        }
    }

    @Test
    fun clearsAnExpiredRoomWithoutAnOpenLobby() = runTest {
        RoomHttpFixture().use { http ->
            val fixture = Fixture(http, StandardTestDispatcher(testScheduler))
            val acquired = fixture.acquired(null, Instant.now().plusSeconds(2))
            fixture.coordinator.restore()
            fixture.coordinator.persist(acquired)
            assertEquals(acquired.room.session, fixture.coordinator.session.value)

            runCurrent()
            advanceTimeBy(3_000)
            runCurrent()

            assertNull(fixture.coordinator.session.value)
            assertNull(fixture.store.saved)
        }
    }

    @Test
    fun ignoresAnOldSessionEmissionAfterTheAccountRecoversDuringStorageWrite() = runTest {
        RoomHttpFixture().use { http ->
            val fixture = Fixture(http, StandardTestDispatcher(testScheduler))
            val owner = SessionState.Authenticated(OWNER)
            val acquired = fixture.acquired(OWNER)
            fixture.coordinator.restore()
            runCurrent()
            fixture.store.onSave = {
                fixture.account.value = SessionState.Guest
                yield()
                fixture.account.value = owner
            }

            assertEquals(RoomResult.Success(acquired.room.session), fixture.coordinator.persist(acquired))
            runCurrent()

            assertEquals(acquired.room.session, fixture.coordinator.session.value)
            assertEquals(acquired.room, fixture.store.saved)
        }
    }

    @Test
    fun cannotFallBackToGuestAdmissionWhileTheAccountIsSwitchingOrBlocked() = runTest {
        RoomHttpFixture().use { http ->
            val fixture = Fixture(http, StandardTestDispatcher(testScheduler))
            val repository = RoomAdmission(fixture.coordinator, http.remote, fixture.store, fixture.accounts)
            val entry = fixture.acquired(OWNER).snapshot.entry.id.toString()

            val staleDraft = repository.join("031482", "QuizFox", accountGeneration = null) as RoomResult.Failed
            assertEquals(RoomFailureReason.ACCOUNT_CHANGED, staleDraft.failure.reason)

            fixture.account.value = SessionState.Blocked(CredentialUnavailableKind.REFRESH_UNCERTAIN)
            assertTrue(repository.create(entry) is RoomResult.Failed)
            assertTrue(repository.join("031482", "QuizFox", accountGeneration = null) is RoomResult.Failed)
            assertEquals(0, http.requestCount)
        }
    }

    @Test
    fun reusesAnUncertainAdmissionKeyUntilTheServerGivesADefiniteAnswer() = runTest {
        RoomHttpFixture().use { http ->
            val fixture = Fixture(http, StandardTestDispatcher(testScheduler))
            val repository = RoomAdmission(fixture.coordinator, http.remote, fixture.store, fixture.accounts)
            fixture.account.value = SessionState.Guest
            val entry = fixture.acquired(null).snapshot.entry.id.toString()

            http.reply(504)
            assertTrue((repository.create(entry) as RoomResult.Failed).failure.uncertain)
            val first = http.request()
            http.reply(409)
            assertTrue(!(repository.create(entry) as RoomResult.Failed).failure.uncertain)
            val retry = http.request()
            http.reply(504)
            repository.create(entry)
            val next = http.request()

            assertEquals(first.getHeader("Idempotency-Key"), retry.getHeader("Idempotency-Key"))
            assertEquals(first.body.readUtf8(), retry.body.readUtf8())
            assertNotEquals(first.getHeader("Idempotency-Key"), next.getHeader("Idempotency-Key"))
        }
    }

    @Test
    fun exitWithoutAcknowledgementUsesTheLatestRosterToConfirmMembershipEnded() = runBlocking {
        RoomHttpFixture().use { http ->
            val fixture = Fixture(http, Dispatchers.IO)
            val room = fixture.participant()
            val snapshot = http.json.decodeFromString<SnapshotDto>(fixture("mobile-room-snapshot"))
            fixture.coordinator.restore()
            fixture.coordinator.persist(room)
            http.reply(504)
            val updated = snapshot.copy(version = snapshot.version + 1, players = emptyList())
            http.reply(200, http.json.encodeToString(updated))

            val result = fixture.coordinator.sendCommand(room.room.id, RoomCommand.Leave)

            assertEquals(RoomResult.Success(Unit), result)
            assertNull(fixture.coordinator.session.value)
            assertNull(fixture.store.saved)
            assertEquals("DELETE", http.request().method)
            assertEquals("GET", http.request().method)
            assertEquals(2, http.requestCount)
        }
    }

    @Test
    fun startEventDuringUnconfirmedLeavePreservesMembershipUntilTheUserRetries() = runBlocking {
        RoomHttpFixture().use { http ->
            val serverSocket = CompletableDeferred<WebSocket>()
            val socketResponse = MockResponse().withWebSocketUpgrade(object : WebSocketListener() {
                override fun onMessage(webSocket: WebSocket, text: String) {
                    webSocket.send(fixture("ws-room-snapshot"))
                    serverSocket.complete(webSocket)
                }
            })
            http.enqueue(socketResponse)
            val sockets = ApiWebSockets { path, listener ->
                val url = http.client.retrofit.baseUrl().resolve(path) ?: error("Invalid room stream path")
                http.client.httpClient.newWebSocket(Request.Builder().url(url).build(), listener)
            }
            val fixture = Fixture(http, Dispatchers.IO, sockets)
            val room = fixture.participant()
            fixture.coordinator.restore()
            fixture.coordinator.persist(room)
            val lobby = (fixture.coordinator.enterLobby(room.room.id) as RoomResult.Success).value
            try {
                withTimeout(5_000) { lobby.states.first { it is RoomStreamState.Active } }
                assertEquals("/api/rooms/${room.room.id}/stream", http.request().path)
                val snapshot = http.json.decodeFromString<SnapshotDto>(fixture("mobile-room-snapshot"))
                val version = snapshot.version + 1
                http.enqueue(MockResponse().setResponseCode(504).setHeadersDelay(600, TimeUnit.MILLISECONDS))
                val sessionId = UUID.randomUUID()
                http.reply(
                    200,
                    http.json.encodeToString(
                        snapshot.copy(version = version, state = "inGame", gameSessionId = sessionId.toString()),
                    ),
                )

                val leave = async { fixture.coordinator.sendCommand(room.room.id, RoomCommand.Leave) }
                assertEquals("DELETE", withContext(Dispatchers.IO) { http.request() }.method)
                val started = """
                    {"type":"room.started","version":$version,"sentAt":"2026-11-19T15:41:00Z",
                     "payload":{"gameSessionId":"$sessionId"}}
                """.trimIndent()
                assertTrue(serverSocket.await().send(started))
                val activeGame = withTimeout(5_000) { lobby.states.first { it is RoomStreamState.Started } }
                    as RoomStreamState.Started

                assertEquals(sessionId, activeGame.gameSessionId)
                assertEquals(room.snapshot.entry, activeGame.last?.entry)
                assertTrue((leave.await() as RoomResult.Failed).failure.uncertain)
                assertEquals("GET", http.request().method)
                assertEquals(3, http.requestCount)
                assertEquals(room.room, fixture.store.saved)
                http.reply(204)

                assertEquals(RoomResult.Success(Unit), fixture.coordinator.sendCommand(room.room.id, RoomCommand.Leave))
                assertEquals("DELETE", http.request().method)
                assertNull(fixture.coordinator.session.value)
                assertNull(fixture.store.saved)
            } finally {
                fixture.coordinator.exitLobby(lobby)
            }
        }
    }

    @Test
    fun fullSnapshotReplacesTheProvisionalStartAtTheSameVersion() = runBlocking {
        RoomHttpFixture().use { http ->
            val serverSocket = CompletableDeferred<WebSocket>()
            val initial = http.json.decodeFromString<CreateRoomResponse>(fixture("tv-create-response")).room
            val ready = initial.copy(permissions = initial.permissions.copy(canStart = true))
            val socketResponse = MockResponse().withWebSocketUpgrade(object : WebSocketListener() {
                override fun onMessage(webSocket: WebSocket, text: String) {
                    webSocket.send(http.snapshotEvent(ready))
                    serverSocket.complete(webSocket)
                }
            })
            http.enqueue(socketResponse)
            val sockets = ApiWebSockets { path, listener ->
                val url = checkNotNull(http.client.retrofit.baseUrl().resolve(path))
                http.client.httpClient.newWebSocket(Request.Builder().url(url).build(), listener)
            }
            val fixture = Fixture(http, Dispatchers.IO, sockets)
            val roomId = RoomId(UUID.fromString(ready.roomId))
            val stored = StoredRoom(
                roomId,
                RoomCredential(RoomRole.HOST, "fixture", Instant.now().plusSeconds(3_600)),
                null,
                OWNER,
            )
            fixture.coordinator.restore()
            fixture.coordinator.persist(AcquiredRoom(stored, ready.toDomain(RoomRole.HOST, http.links)))
            val lobby = (fixture.coordinator.enterLobby(roomId) as RoomResult.Success).value
            try {
                withTimeout(5_000) { lobby.states.first { it is RoomStreamState.Active } }
                val next = ready.version + 1
                http.reply(202, """{"roomId":"$roomId","state":"starting","version":$next}""")
                val start = RoomCommand.Start(ready.version, UUID.randomUUID())
                assertEquals(RoomResult.Success(Unit), fixture.coordinator.sendCommand(roomId, start))
                assertEquals(next, (lobby.states.value as RoomStreamState.Active).snapshot.version)

                val confirmed = initial.copy(version = next, state = "starting")
                assertTrue(serverSocket.await().send(http.snapshotEvent(confirmed)))
                val updated = withTimeout(5_000) {
                    lobby.states.first { it is RoomStreamState.Active && !it.snapshot.permissions.canStart }
                } as RoomStreamState.Active
                assertEquals(confirmed.toDomain(RoomRole.HOST, http.links), updated.snapshot)
            } finally {
                fixture.coordinator.exitLobby(lobby)
            }
        }
    }

    @Test
    fun foregroundKeepsTheSocketAcrossLobbyExitAndRestoresGameWithoutStartedEvent() = runBlocking {
        RoomHttpFixture().use { http ->
            val dto = http.json.decodeFromString<SnapshotDto>(fixture("mobile-room-snapshot"))
            val gameId = UUID.randomUUID()
            val game = dto.copy(state = "inGame", version = dto.version + 1, gameSessionId = gameId.toString())
            val server = CompletableDeferred<WebSocket>()
            http.enqueue(
                MockResponse().withWebSocketUpgrade(object : WebSocketListener() {
                    override fun onMessage(webSocket: WebSocket, text: String) {
                        if (server.complete(webSocket)) webSocket.send(http.snapshotEvent(dto))
                    }
                }),
            )
            val sockets = ApiWebSockets { path, listener ->
                val url = checkNotNull(http.client.retrofit.baseUrl().resolve(path))
                http.client.httpClient.newWebSocket(Request.Builder().url(url).build(), listener)
            }
            val fixture = Fixture(http, Dispatchers.IO, sockets)
            val room = fixture.participant()
            fixture.coordinator.restore()
            fixture.coordinator.persist(room)
            val foreground = launch { fixture.coordinator.foreground.run() }
            try {
                val lobby = (fixture.coordinator.enterLobby(room.room.id) as RoomResult.Success).value
                withTimeout(5_000) { lobby.states.first { it is RoomStreamState.Active } }
                fixture.coordinator.exitLobby(lobby)
                withTimeout(5_000) {
                    val ws = server.await()
                    assertTrue(ws.send(http.snapshotEvent(game)))
                    assertTrue(
                        ws.send(
                            """{"type":"game.snapshot","version":1,"sentAt":"2026-12-10T08:00:00Z","payload":""" +
                                """{"roomId":"${game.roomId}","gameSessionId":"$gameId"}}""",
                        ),
                    )
                    val state = fixture.coordinator.gameRoom.first {
                        (it as? RoomResult.Success)?.value?.frame != null
                    } as RoomResult.Success<RoomGameRoom?>
                    assertEquals(gameId, state.value?.stream?.gameSessionId)
                    assertEquals(1L, state.value?.frame?.version)
                    assertEquals(1, http.requestCount)
                }
            } finally {
                foreground.cancelAndJoin()
                server.await().close(1000, null)
            }
        }
    }

    private class Fixture(
        private val http: RoomHttpFixture,
        dispatcher: CoroutineDispatcher,
        sockets: ApiWebSockets = ApiWebSockets { _, _ -> null },
    ) {
        val store = MemoryStore()
        val account = MutableStateFlow<SessionState>(SessionState.Authenticated(OWNER))
        val accounts = RoomAccountState { account }
        val coordinator = RoomSessionCoordinator(
            store,
            http.remote,
            RoomStreamConnector(sockets, http.json, RoomStreamDecoder(http.json, http.links)),
            accounts,
            object : DispatcherProvider {
                override val default = dispatcher
                override val io = dispatcher
            },
        )

        fun participant(): AcquiredRoom {
            val dto = http.json.decodeFromString<JoinRoomResponse>(fixture("mobile-join-response"))
            val snapshot = dto.room.toDomain(RoomRole.PARTICIPANT, http.links)
            val credential = RoomCredential(RoomRole.PARTICIPANT, "fixture", Instant.now().plusSeconds(3_600))
            val self = snapshot.players.single().id
            return AcquiredRoom(StoredRoom(snapshot.roomId, credential, self, null), snapshot)
        }

        fun acquired(owner: Long?, expiresAt: Instant = Instant.now().plus(1, ChronoUnit.DAYS)): AcquiredRoom {
            val dto = http.json.decodeFromString<CreateRoomResponse>(fixture("tv-create-response"))
            val id = RoomId(UUID.randomUUID())
            val snapshot = dto.room.toDomain(RoomRole.HOST, http.links).copy(roomId = id)
            val credential = RoomCredential(RoomRole.HOST, "fixture", expiresAt)
            return AcquiredRoom(StoredRoom(id, credential, null, owner), snapshot)
        }
    }

    private class MemoryStore : RoomCredentialStore {
        var saved: StoredRoom? = null
        var onSave: suspend () -> Unit = {}
        private val installation = UUID.randomUUID().toString()

        override suspend fun load(): StoredRoom? = saved

        override suspend fun save(room: StoredRoom) {
            saved = room
            onSave()
        }

        override suspend fun clear() {
            saved = null
        }

        override suspend fun installationId(): String = installation
    }

    private companion object {
        const val OWNER = 7L
    }
}

private fun RoomHttpFixture.snapshotEvent(snapshot: SnapshotDto) =
    """{"type":"room.snapshot","version":${snapshot.version},"sentAt":"2026-11-19T15:25:10Z","payload":""" +
        json.encodeToString(snapshot) + "}"
