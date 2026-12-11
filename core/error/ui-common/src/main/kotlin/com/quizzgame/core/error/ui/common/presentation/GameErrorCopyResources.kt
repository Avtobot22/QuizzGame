package com.quizzgame.core.error.ui.common.presentation

import com.quizzgame.core.error.presentation.ErrorCopyKey
import com.quizzgame.core.error.ui.common.R
import com.quizzgame.core.ui.status.QuizzStatusIcon

internal fun gameErrorCopyResources(key: ErrorCopyKey): ErrorCopyResources = when (key) {
    ErrorCopyKey.GAME_RECONNECTING -> ErrorCopyResources(
        R.string.quizz_error_game_reconnecting,
        QuizzStatusIcon.NETWORK,
    )
    ErrorCopyKey.GAME_SESSION_ENDED -> ErrorCopyResources(
        R.string.quizz_error_game_session_ended,
        QuizzStatusIcon.ROOM,
    )
    ErrorCopyKey.GAME_VERSION_UNSUPPORTED -> ErrorCopyResources(
        R.string.quizz_error_game_version_unsupported,
        QuizzStatusIcon.GENERIC,
    )
    else -> error("Expected a game connection error")
}
