package com.quizzgame.feature.gamemode.tv.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.quizzgame.core.designsystem.tv.preview.QuizzTvPreviewScreen
import com.quizzgame.feature.gamemode.tv.presentation.GameModeSelectionState
import com.quizzgame.feature.gamemode.tv.presentation.TvModeHostState
import com.quizzgame.feature.gamemode.tv.ui.GameModeSelectionContent

@Preview(locale = "ru", widthDp = 960, heightDp = 540)
@Composable
internal fun TvGameModeSelectionPreview(
    @PreviewParameter(GameModeSelectionPreviewProvider::class) state: GameModeSelectionState,
) {
    QuizzTvPreviewScreen {
        GameModeSelectionContent(state, TvModeHostState(), {}, {}, {}, {})
    }
}
