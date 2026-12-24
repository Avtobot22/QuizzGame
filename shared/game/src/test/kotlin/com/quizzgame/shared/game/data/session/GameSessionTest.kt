package com.quizzgame.shared.game.data.session

import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.shared.game.data.dto.GameAnswerDto
import com.quizzgame.shared.game.data.mapper.GameProjection
import com.quizzgame.shared.game.data.mapper.toDomain
import com.quizzgame.shared.game.domain.entity.AnswerSubmissionState
import com.quizzgame.shared.game.domain.entity.GameConnectionState
import com.quizzgame.shared.game.domain.entity.GameFailure
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.presentation.GameUiState
import com.quizzgame.shared.room.domain.entity.result.RoomFailure
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.RoomRole
import com.quizzgame.shared.room.domain.entity.session.RoomStreamState
import com.quizzgame.shared.room.domain.repository.RoomGameRoom
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class GameSessionTest {
    private val fixture = GameFixture()

    @Test
    fun versionJumpIsValidAndEqualVersionConflictIsRejected() {
        val snapshot = fixture.projection.snapshot
        assertEquals(ProjectionDecision.STALE, reduceGame(snapshot, snapshot.copy(version = snapshot.version - 1)))
        assertEquals(ProjectionDecision.SAME, reduceGame(snapshot, snapshot.copy()))
        assertEquals(ProjectionDecision.CONFLICT, reduceGame(snapshot, snapshot.copy(answerProgress = null)))
        assertEquals(ProjectionDecision.APPLY, reduceGame(snapshot, snapshot.copy(version = snapshot.version + 12)))
        val lateDeadline = snapshot.timing.copy(deadlineAt = snapshot.timing.deadlineAt?.plusSeconds(1))
        assertEquals(
            ProjectionDecision.CONFLICT,
            reduceGame(
                snapshot,
                snapshot.copy(version = snapshot.version + 1, timing = lateDeadline),
            ),
        )
    }

    @Test
    fun uncertainSubmissionRetriesWithSameKeyAndSnapshotLocksAfterLostAck() {
        val live = fixture.session.apply(fixture.projection, fixture.anchor)
        val sent = checkNotNull(live.prepareAnswer(listOf("c"), retry = false, now = 1_200L))
        val attempt = checkNotNull(sent.answerAttempt)
        assertNull(sent.prepareAnswer(listOf("a"), retry = false, now = 1_300L))
        val unknown = sent.applyAnswer(
            RoomResult.Failed(RoomFailure(AppFailure.OperationInterrupted, uncertain = true)),
            fixture.json,
        )
        val retry = checkNotNull(unknown.prepareAnswer(emptyList(), retry = true, now = 1_400L))
        assertSame(attempt, retry.answerAttempt)

        val own = checkNotNull(fixture.dto.self).copy(
            answer = GameAnswerDto("accepted", attempt.commandId.toString(), attempt.selection, fixture.dto.serverTime),
        )
        val accepted = fixture.dto.copy(gameVersion = fixture.dto.gameVersion + 1, self = own)
            .toDomain(fixture.id, fixture.member, null)
        val restored = fixture.session.apply(accepted, fixture.anchor)
        assertEquals(AnswerSubmissionState.Accepted(listOf("c"), attempt.commandId), restored.state.submission)
        assertNull(restored.prepareAnswer(listOf("a"), retry = false, now = 1_500L))
    }

    @Test
    fun noAnswerBeforeClockSyncOrAfterDeadline() {
        val unanchored = fixture.session.apply(fixture.projection)
        assertNull(unanchored.prepareAnswer(listOf("a"), retry = false, now = 1_500L))
        val live = fixture.session.apply(fixture.projection, fixture.anchor)
        assertNotNull(live.prepareAnswer(listOf("a"), retry = false, now = 1_500L))
        assertNull(live.prepareAnswer(listOf("a"), retry = false, now = 20_000L))
    }

    @Test
    fun closedAndRevealedQuestionsCannotReopenEvenIfVersionsAdvance() {
        val open = fixture.projection.snapshot
        val closed = open.copy(version = 43, phase = GamePhase.QUESTION_CLOSED, phaseId = UUID(1, 2))
        val reveal = closed.copy(version = 44, phase = GamePhase.REVEAL, phaseId = UUID(1, 3))
        assertEquals(ProjectionDecision.APPLY, reduceGame(open, reveal))
        assertEquals(ProjectionDecision.CONFLICT, reduceGame(closed, open.copy(version = 45)))
        assertEquals(ProjectionDecision.CONFLICT, reduceGame(reveal, open.copy(version = 45)))
        assertEquals(ProjectionDecision.CONFLICT, reduceGame(reveal, closed.copy(version = 45)))
        val question = checkNotNull(open.question)
        val next = open.copy(version = 46, question = question.copy(instanceId = UUID(1, 4), index = 4))
        assertEquals(ProjectionDecision.CONFLICT, reduceGame(open, next))
        assertEquals(ProjectionDecision.APPLY, reduceGame(open, next.copy(phaseId = UUID(1, 5))))
        val state = GameUiState(fixture.session.state.copy(snapshot = closed), draft = listOf("c"))
        assertTrue(state.selected.isEmpty())
    }

    @Test
    fun leaderboardAndReconnectDoNotResetTheLastPlayedQuestion() {
        val live = fixture.session.apply(fixture.projection, fixture.anchor)
        val open = fixture.projection.snapshot
        val board = open.copy(version = 43, phase = GamePhase.LEADERBOARD, phaseId = UUID(1, 1), question = null)
        val time = fixture.projection.serverTime
        val reconnected = live.apply(GameProjection(board, time)).disconnected()
        val repeated = open.copy(version = 44)
        val invalid = reconnected.apply(GameProjection(repeated, time), fixture.anchor)
        assertEquals(GameFailure.InvalidProjection, invalid.state.failure)
        assertEquals(board, invalid.state.snapshot)
        val next = repeated.copy(question = checkNotNull(open.question).copy(index = 4, instanceId = UUID(1, 2)))
        assertEquals(next, reconnected.apply(GameProjection(next, time), fixture.anchor).state.snapshot)
    }

    @Test
    fun changingMembershipOrGameInTheSameRoomHidesPrivateAnswers() {
        val current = fixture.session.apply(fixture.projection, fixture.anchor).copy(liveKey = fixture.key)
        val game = fixture.id
        val member = RoomGameRoom(fixture.member, RoomStreamState.Started(game.sessionId), 1L, null, true)
        fun visible(room: RoomGameRoom) = visibleGameState(game, current, RoomResult.Success(room), game)
        assertTrue(visible(member).interactive)
        assertEquals(false, visible(member.copy(epoch = 2L)).interactive)
        assertNull(visible(member.copy(session = fixture.member.copy(role = RoomRole.HOST))).snapshot)
        val replaced = visible(member.copy(stream = RoomStreamState.Started(UUID(1, 6))))
        assertNull(replaced.snapshot)
        assertEquals(GameConnectionState.MEMBERSHIP_ENDED, replaced.connection)
    }

    @Test
    fun firstHttpClockSampleEnablesTheNewerSocketQuestionWithoutRollingItBack() {
        val latest = fixture.projection.snapshot.copy(version = 43, answerProgress = null)
        val socket = fixture.session.apply(GameProjection(latest, fixture.projection.serverTime))
        assertEquals(GameConnectionState.CONNECTING, socket.state.connection)
        val synced = socket.apply(fixture.projection, fixture.anchor)
        assertSame(latest, synced.state.snapshot)
        assertNotNull(synced.prepareAnswer(listOf("c"), retry = false, now = 1_200L))
        val conflict = socket.invalidProjection().apply(fixture.projection, fixture.anchor)
        assertEquals(GameConnectionState.RECONNECTING, conflict.state.connection)
        assertNull(conflict.state.anchor)
    }

    @Test
    fun monotonicClockRejectsSlowSamples() {
        val anchor = fixture.anchor
        assertEquals(50L, anchor.uncertaintyMillis)
        assertEquals(fixture.projection.serverTime.toEpochMilli() + 1_050L, anchor.serverNow(2_100L))
        assertSame(anchor, fixture.clock.anchor(anchor, fixture.projection.serverTime, 1_200, 3_200))
    }
}
