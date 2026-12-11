package com.quizzgame.feature.game.tv.ui.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.quizzgame.shared.game.presentation.GameUiState
import com.quizzgame.shared.game.presentation.preview.gamePreviewStates

internal class TvGamePreviewProvider : PreviewParameterProvider<GameUiState> {
    override val values = gamePreviewStates(tv = true)
}
