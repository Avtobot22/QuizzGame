package com.quizzgame.shared.game.data.session

import com.quizzgame.shared.game.data.mapper.validSelection
import com.quizzgame.shared.game.domain.entity.AnswerSubmissionState
import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GameConnectionState
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import com.quizzgame.shared.game.domain.entity.OwnAnswer
import com.quizzgame.shared.game.domain.entity.QuestionContent

internal fun GameSession.prepareAnswer(selection: List<String>, retry: Boolean, now: Long): GameSession? {
    val snapshot = state.snapshot ?: return null
    val question = snapshot.question ?: return null
    if (!answerWindowOpen(snapshot, now)) return null
    val attempt = answerFor(snapshot, question, selection, retry) ?: return null
    return copy(
        answerAttempt = attempt,
        state = state.copy(submission = AnswerSubmissionState.Sending(attempt.selection), failure = null),
    )
}

private fun GameSession.answerWindowOpen(snapshot: GameSnapshot, now: Long): Boolean {
    val anchor = state.anchor ?: return false
    val deadline = snapshot.timing.deadlineAt ?: return false
    val open = snapshot.phase == GamePhase.QUESTION_OPEN && snapshot.permissions.canAnswer
    return open && state.connection == GameConnectionState.LIVE &&
        snapshot.self?.answer !is OwnAnswer.Accepted && anchor.remaining(deadline, now) > 0L
}

private fun GameSession.answerFor(
    snapshot: GameSnapshot,
    question: QuestionContent,
    selection: List<String>,
    retry: Boolean,
): AnswerAttempt? = when {
    retry && state.submission is AnswerSubmissionState.Unknown -> answerAttempt?.takeIf {
        it.instanceId == question.instanceId && it.phaseId == snapshot.phaseId
    }
    !retry && state.submission == AnswerSubmissionState.Idle && question.validSelection(selection) ->
        answerAttempt(snapshot, question, selection)
    else -> null
}

internal fun GameSession.prepareHostCommand(command: GameCommand, now: Long): GameSession? {
    val snapshot = state.snapshot ?: return null
    val lease = presenceLease ?: return null
    if (!allowsHostCommand(snapshot, command, now)) return null
    val pending = hostAttempt
    val matches = pending?.kind == command
    if (pending != null && !matches && command != GameCommand.ABORT) return null
    val attempt = pending?.takeIf {
        val leaseMatches = command != GameCommand.RESUME || it.lease == lease
        matches && it.phaseId == snapshot.phaseId && leaseMatches
    }
        ?: hostCommand(snapshot, command, lease)
    return copy(hostAttempt = attempt, state = state.copy(commandPending = true, failure = null))
}

private fun GameSession.allowsHostCommand(snapshot: GameSnapshot, command: GameCommand, now: Long): Boolean {
    val anchor = state.anchor ?: return false
    if (state.connection != GameConnectionState.LIVE || state.commandPending) return false
    return when (command) {
        GameCommand.ADVANCE ->
            snapshot.permissions.canAdvance &&
                snapshot.timing.advanceAvailableAt?.let { anchor.remaining(it, now) == 0L } != false
        GameCommand.MEDIA_READY -> snapshot.permissions.canReportMediaReady
        GameCommand.RESUME -> snapshot.permissions.canResume
        GameCommand.ABORT -> snapshot.permissions.canAbort
    }
}
