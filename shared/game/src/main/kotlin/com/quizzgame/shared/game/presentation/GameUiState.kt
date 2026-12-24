package com.quizzgame.shared.game.presentation

import com.quizzgame.shared.game.domain.entity.AnswerInteraction
import com.quizzgame.shared.game.domain.entity.AnswerSubmissionState
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.domain.entity.GameState
import com.quizzgame.shared.game.domain.entity.OwnAnswer
import com.quizzgame.shared.room.domain.entity.result.RoomFailure

data class GameUiState(
    val game: GameState = GameState(),
    val draft: List<String> = emptyList(),
    val exiting: Boolean = false,
    val exited: Boolean = false,
    val exitFailure: RoomFailure? = null,
) {
    val snapshot get() = game.snapshot
    val question get() = snapshot?.question
    val currentScore get() = snapshot?.takeUnless { it.phase.terminal }?.self?.score
    val selected get() = if (snapshot?.phase != GamePhase.QUESTION_OPEN) {
        (snapshot?.self?.answer as? OwnAnswer.Accepted)?.selection.orEmpty()
    } else {
        when (val status = game.submission) {
            is AnswerSubmissionState.Accepted -> status.selection
            is AnswerSubmissionState.Sending -> status.selection
            is AnswerSubmissionState.Unknown -> status.selection
            AnswerSubmissionState.Idle -> draft
        }
    }
    val hostReady get() = game.interactive && game.presenceReady && !game.commandPending
    val canAnswer get() = game.interactive && snapshot?.phase == GamePhase.QUESTION_OPEN &&
        snapshot?.permissions?.canAnswer == true
    val editable get() = canAnswer && game.submission == AnswerSubmissionState.Idle
    val canSubmit get() = editable &&
        (question?.interaction as? AnswerInteraction.MultiChoice)?.let {
            draft.size in it.minSelections..it.maxSelections
        } == true
}
