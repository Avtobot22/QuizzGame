package com.quizzgame.shared.game.data.session

import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.shared.game.data.mapper.GameProjection
import com.quizzgame.shared.game.domain.entity.AnswerSubmissionState
import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GameFailure
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import com.quizzgame.shared.room.domain.entity.result.RoomFailure
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.RoomRole
import com.quizzgame.shared.room.domain.repository.RoomGameKey
import com.quizzgame.shared.room.domain.repository.RoomGameOperation
import com.quizzgame.shared.room.domain.repository.RoomGameRoom
import com.quizzgame.shared.room.domain.repository.RoomGameTransport
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class GameMutationsTest {
    private val fixture = GameFixture()
    private val open = fixture.projection.snapshot
    private val server = TestTransport()
    private val clock = GameClock { 1_200L }
    private val lock = Mutex()
    private val session = MutableStateFlow<GameSession?>(
        fixture.session.apply(fixture.projection, fixture.anchor).copy(liveKey = fixture.key),
    )
    private val current get() = checkNotNull(session.value)
    private val mutations = GameMutations(
        server,
        clock,
        fixture.json,
        lock,
        MutableStateFlow(fixture.id),
        session,
        GameProjectionSync(server, clock, fixture.json, lock, session),
    )

    @Test
    fun cancelledAnswerRequiresExplicitRetryWithOriginalKeyAndBody() = runTest {
        val selection = listOf("c")
        val sending = launch { mutations.submit(open.key, selection, retry = false) }
        runCurrent()
        assertEquals(AnswerSubmissionState.Sending(selection), current.state.submission)
        sending.cancelAndJoin()
        assertTrue(sending.isCancelled)
        assertEquals(AnswerSubmissionState.Unknown(selection), current.state.submission)
        mutations.submit(open.key, listOf("a"), retry = false)
        assertEquals(1, server.calls.size)
        val retry = launch { mutations.submit(open.key, emptyList(), retry = true) }
        runCurrent()
        retry.cancelAndJoin()
        assertEquals(2, server.calls.size)
        assertEquals(server.calls.first(), server.calls.last())
    }

    @Test
    fun lateTapAndCancellationCannotAffectAnotherQuestionWithTheSameOptions() = runTest {
        val sending = launch { mutations.submit(open.key, listOf("c"), retry = false) }
        runCurrent()
        val next = open.copy(
            version = 43,
            phaseId = UUID(1, 2),
            question = checkNotNull(open.question).copy(index = 4, instanceId = UUID(1, 3)),
        )
        session.value = current.apply(GameProjection(next, fixture.projection.serverTime))
        sending.cancelAndJoin()
        server.reject = true
        mutations.submit(open.key, listOf("c"), retry = false)
        assertEquals(1, server.calls.size)
        assertEquals(AnswerSubmissionState.Idle, current.state.submission)
        assertNull(current.state.failure)
        mutations.submit(next.key, listOf("c"), retry = false)
        assertEquals(2, server.calls.size)
        assertTrue(current.state.failure is GameFailure.Transport)
    }

    @Test
    fun cancelledAdvanceUnlocksTheHostAndRejectedRetryRemainsVisible() = runTest {
        val board = hostBoard()
        mutations.command(open.key, GameCommand.ADVANCE)
        assertTrue(server.calls.isEmpty())
        val pending = launch { mutations.command(board.key, GameCommand.ADVANCE) }
        runCurrent()
        assertTrue(current.state.commandPending)
        pending.cancelAndJoin()
        assertFalse(current.state.commandPending)
        server.reject = true
        mutations.command(board.key, GameCommand.ADVANCE)
        assertEquals(2, server.calls.size)
        assertEquals(server.calls.first(), server.calls.last())
        assertFalse(current.state.commandPending)
        assertTrue(current.state.failure is GameFailure.Transport)
        assertNull(current.hostAttempt)
    }

    private fun hostBoard(): GameSnapshot {
        val board = open.copy(
            phase = GamePhase.LEADERBOARD,
            phaseId = UUID(1, 4),
            question = null,
            self = null,
            permissions = open.permissions.copy(canAdvance = true, canAnswer = false),
        )
        session.value = current.copy(
            room = fixture.member.copy(role = RoomRole.HOST),
            presenceLease = UUID(1, 5),
            state = current.state.copy(snapshot = board, presenceReady = true),
        )
        return board
    }

    private class TestTransport : RoomGameTransport {
        override val current = MutableStateFlow<RoomResult<RoomGameRoom?>?>(null)
        val calls = mutableListOf<Pair<UUID, JsonObject>>()
        var reject = false

        override suspend fun whileForeground() = Unit

        override suspend fun reconnect() = Unit

        override suspend fun request(
            key: RoomGameKey,
            operation: RoomGameOperation,
            commandId: UUID?,
            body: JsonObject?,
        ): RoomResult<JsonObject> {
            calls.add(checkNotNull(commandId) to checkNotNull(body))
            if (reject) return RoomResult.Failed(RoomFailure(AppFailure.OperationInterrupted))
            awaitCancellation()
        }
    }
}
