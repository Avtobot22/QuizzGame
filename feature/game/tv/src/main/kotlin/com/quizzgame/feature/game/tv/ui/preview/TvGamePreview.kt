package com.quizzgame.feature.game.tv.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.quizzgame.core.designsystem.tv.preview.QuizzTvPreviewScreen
import com.quizzgame.feature.game.tv.ui.TvGameContent
import com.quizzgame.shared.game.presentation.GameUiState

@Preview(widthDp = 960, heightDp = 540, showBackground = true)
@Composable
private fun TvGamePreview(@PreviewParameter(TvGamePreviewProvider::class) state: GameUiState) {
    QuizzTvPreviewScreen { TvGameContent(state, {}, {}) }
}
