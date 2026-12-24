package com.quizzgame.shared.game.data.session

import com.quizzgame.core.coroutines.DispatcherProvider
import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GameFailure
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.domain.entity.GamePhaseKey
import com.quizzgame.shared.game.domain.entity.GameState
import com.quizzgame.shared.game.domain.repository.GameRepository
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.gameSessionId
import com.quizzgame.shared.room.domain.repository.RoomGameKey
import com.quizzgame.shared.room.domain.repository.RoomGameRoom
import com.quizzgame.shared.room.domain.repository.RoomGameTransport
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Singleton
internal class GameSessionCoordinator @Inject constructor(
    private val transport: RoomGameTransport,
    clock: GameClock,
    private val presence: GamePresence,
    dispatchers: DispatcherProvider,
    json: Json,
    private val activeGameAbort: ActiveGameAbort,
) : GameRepository {

    private val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private val lock = Mutex()
    private val foreground = Mutex()
    private val screen = MutableStateFlow<GameId?>(null)
    private val session = MutableStateFlow<GameSession?>(null)
    private val projections = GameProjectionSync(transport, clock, json, lock, session)
    private val mutations = GameMutations(transport, clock, json, lock, screen, session, projections)

    init {
        scope.launch {
            combine(transport.current, screen, ::Pair).collect { (room, game) ->
                val reconnect = lock.withLock { updateRoom(room, game) }
                if (reconnect) transport.reconnect()
            }
        }
    }

    override fun observe(game: GameId): Flow<GameState> = combine(
        session,
        transport.current,
        screen,
    ) { current, room, active ->
        visibleGameState(game, current, room, active)
    }.distinctUntilChanged()

    override fun observeActive() = transport.current.map(::activeGame).distinctUntilChanged()

    override suspend fun whilePlaying(game: GameId): Unit = foreground.withLock {
        coroutineScope {
            screen.value = game
            try {
                launch {
                    session.map { it?.takeIf { value -> value.id == game }?.liveKey }
                        .distinctUntilChanged().collectLatest { key -> if (key != null) projections.sync(key) }
                }
                session.map { it?.presenceKey(game) }.distinctUntilChanged().collectLatest { key ->
                    if (key != null) {
                        while (true) {
                            presence.maintain(key) { lease -> updateLease(key, lease) }
                            delay(PRESENCE_RETRY_MS.milliseconds)
                        }
                    }
                }
            } finally {
                if (screen.value == game) screen.value = null
            }
        }
    }

    override suspend fun abortActive(game: GameId) = activeGameAbort.abort(game)

    override suspend fun reconnect() = transport.reconnect()

    private fun updateRoom(result: RoomResult<RoomGameRoom?>?, game: GameId?): Boolean {
        val room = (result as? RoomResult.Success)?.value
        val expected = room?.stream?.gameSessionId?.let { GameId(room.session.roomId, it) }
        val previous = session.value?.takeIf { it.id == expected && it.room == room.session }
        if (room == null || expected == null || game != expected) {
            session.value = previous?.disconnected()
            return false
        }
        val key = RoomGameKey(expected.roomId, expected.sessionId, room.epoch)
        val current = previous?.forConnection(key) ?: GameSession(expected, room.session, key, GameState())
        val frame = room.frame
        val live = current.copy(liveKey = key)
        val applied = when {
            !room.live -> current.disconnected()
            frame == null || frame === current.frame -> live
            frame.conflict -> live.copy(frame = frame).invalidProjection()
            else -> projections.acceptFrame(live, frame)
        }
        session.value = applied
        return room.live && frame !== current.frame && applied.state.failure == GameFailure.InvalidProjection
    }

    private suspend fun updateLease(key: RoomGameKey, lease: UUID?) = lock.withLock {
        val current = session.value?.takeIf { it.liveKey == key } ?: return@withLock
        session.value = current.copy(presenceLease = lease, state = current.state.copy(presenceReady = lease != null))
    }

    override suspend fun submit(phase: GamePhaseKey, selection: List<String>) = mutations.submit(
        phase,
        selection,
        retry = false,
    )

    override suspend fun retryAnswer(phase: GamePhaseKey) = mutations.submit(phase, emptyList(), retry = true)

    override suspend fun command(phase: GamePhaseKey, command: GameCommand) = mutations.command(phase, command)
}

private const val PRESENCE_RETRY_MS = 5_000L
