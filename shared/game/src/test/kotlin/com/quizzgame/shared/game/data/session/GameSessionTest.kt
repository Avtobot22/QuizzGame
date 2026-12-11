package com.quizzgame.shared.game.data.session

import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.shared.game.data.dto.GameAnswerDto
import com.quizzgame.shared.game.data.mapper.toDomain
import com.quizzgame.shared.game.domain.entity.AnswerSubmissionState
import com.quizzgame.shared.room.domain.entity.result.RoomFailure
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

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
    fun monotonicClockRejectsSlowSamples() {
        val anchor = fixture.anchor
        assertEquals(50L, anchor.uncertaintyMillis)
        assertEquals(fixture.projection.serverTime.toEpochMilli() + 1_050L, anchor.serverNow(2_100L))
        assertSame(anchor, fixture.clock.anchor(anchor, fixture.projection.serverTime, 1_200, 3_200))
    }
}
