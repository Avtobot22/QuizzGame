package com.quizzgame.shared.game.presentation

import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.presentation.ErrorCopyKey
import com.quizzgame.core.error.presentation.ErrorPresentationSpec
import com.quizzgame.core.error.presentation.ErrorSurface
import com.quizzgame.shared.game.domain.entity.GameConnectionState

/** Повтор доступен при обрыве связи. Несовместимость и закрытая комната требуют выхода. */
fun GameUiState.connectionError(): ErrorPresentationSpec? = when (game.connection) {
    GameConnectionState.LIVE, GameConnectionState.CONNECTING -> null

    GameConnectionState.RECONNECTING -> ErrorPresentationSpec(
        surface = if (snapshot == null) ErrorSurface.BLOCKING else ErrorSurface.BANNER,
        title = ErrorCopyKey.GAME_RECONNECTING,
        actions = if (snapshot == null) {
            listOf(ErrorActionKind.RETRY, ErrorActionKind.GO_BACK)
        } else {
            listOf(ErrorActionKind.RETRY)
        },
    )

    GameConnectionState.INCOMPATIBLE -> ErrorPresentationSpec(
        surface = ErrorSurface.BLOCKING,
        title = ErrorCopyKey.GAME_VERSION_UNSUPPORTED,
        actions = listOf(ErrorActionKind.GO_BACK),
    )

    GameConnectionState.MEMBERSHIP_ENDED -> ErrorPresentationSpec(
        surface = ErrorSurface.BLOCKING,
        title = ErrorCopyKey.GAME_SESSION_ENDED,
        actions = listOf(ErrorActionKind.GO_BACK),
    )
}
