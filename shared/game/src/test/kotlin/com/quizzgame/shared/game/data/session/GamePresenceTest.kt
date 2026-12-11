package com.quizzgame.shared.game.data.session

import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.repository.RoomGameKey
import com.quizzgame.shared.room.domain.repository.RoomGameOperation
import com.quizzgame.shared.room.domain.repository.RoomGameRoom
import com.quizzgame.shared.room.domain.repository.RoomGameTransport
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class GamePresenceTest {
    @Test
    fun stoppingGameScreenEndsPresenceWithoutRunningAnotherHeartbeat() = runTest {
        val server = PresenceServer()
        val fixture = GameFixture()
        val coordinator = GamePresence(server, fixture.json)
        val leases = mutableListOf<UUID?>()
        val screen = launch { coordinator.maintain(fixture.key) { leases.add(it) } }

        runCurrent()
        assertEquals(listOf("enter"), server.kinds)
        assertEquals(server.lease, leases.single())
        advanceTimeBy(5_001)
        assertEquals(listOf("enter", "heartbeat"), server.kinds)
        screen.cancelAndJoin()
        advanceTimeBy(15_000)

        assertEquals(listOf("enter", "heartbeat", "exit"), server.kinds)
        assertEquals(listOf(0L, 1L, 2L), server.sequences)
        assertEquals(RoomGameOperation.PRESENCE_EXIT, server.operations.last())
        assertNull(leases.last())
    }

    private class PresenceServer : RoomGameTransport {
        val lease = UUID(0, 5)
        val kinds = mutableListOf<String>()
        val sequences = mutableListOf<Long>()
        val operations = mutableListOf<RoomGameOperation>()
        override val current = MutableStateFlow<RoomResult<RoomGameRoom?>?>(null)

        override suspend fun whileForeground() = Unit

        override suspend fun reconnect() = Unit

        override suspend fun request(
            key: RoomGameKey,
            operation: RoomGameOperation,
            commandId: UUID?,
            body: JsonObject?,
        ): RoomResult<JsonObject> {
            val request = requireNotNull(body)
            val kind = (request["kind"] as JsonPrimitive).content
            kinds.add(kind)
            sequences.add((request["sequence"] as JsonPrimitive).content.toLong())
            operations.add(operation)
            if (kind != "enter") assertEquals(JsonPrimitive(lease.toString()), request["presenceLeaseId"])
            return RoomResult.Success(
                JsonObject(
                    mapOf(
                        "presenceLeaseId" to JsonPrimitive(lease.toString()),
                        "expiresAt" to JsonPrimitive("2026-12-10T09:00:15Z"),
                        "serverTime" to JsonPrimitive("2026-12-10T09:00:00Z"),
                    ),
                ),
            )
        }
    }
}
