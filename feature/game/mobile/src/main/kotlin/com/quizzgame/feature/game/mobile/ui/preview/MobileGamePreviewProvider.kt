package com.quizzgame.feature.game.mobile.ui.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.quizzgame.shared.game.presentation.GameUiState
import com.quizzgame.shared.game.presentation.preview.gamePreviewStates

internal class MobileGamePreviewProvider : PreviewParameterProvider<GameUiState> {
    override val values = gamePreviewStates(tv = false)
}
