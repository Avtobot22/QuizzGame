package com.quizzgame.shared.game.domain.entity

import com.quizzgame.shared.room.domain.entity.result.RoomFailure
import java.util.UUID

data class GameState(
    val snapshot: GameSnapshot? = null,
    val connection: GameConnectionState = GameConnectionState.CONNECTING,
    val anchor: GameTimeAnchor? = null,
    val submission: AnswerSubmissionState = AnswerSubmissionState.Idle,
    val presenceReady: Boolean = false,
    val commandPending: Boolean = false,
    val failure: GameFailure? = null,
    val foreground: Boolean = false,
) {

    val interactive: Boolean get() = foreground && connection == GameConnectionState.LIVE && anchor != null
}

enum class GameConnectionState {
    CONNECTING,
    LIVE,
    RECONNECTING,
    MEMBERSHIP_ENDED,
    INCOMPATIBLE,
}

sealed interface AnswerSubmissionState {
    data object Idle : AnswerSubmissionState
    data class Sending(val selection: List<String>) : AnswerSubmissionState
    data class Unknown(val selection: List<String>) : AnswerSubmissionState
    data class Accepted(val selection: List<String>, val commandId: UUID) : AnswerSubmissionState
}

sealed interface GameFailure {
    data class Transport(val failure: RoomFailure) : GameFailure
    data object InvalidProjection : GameFailure
    data object UnsupportedProtocol : GameFailure
    data object MediaUnavailable : GameFailure
}
