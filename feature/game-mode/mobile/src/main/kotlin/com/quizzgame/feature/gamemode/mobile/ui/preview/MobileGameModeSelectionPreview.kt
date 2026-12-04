package com.quizzgame.feature.gamemode.mobile.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.quizzgame.core.designsystem.mobile.preview.QuizzMobilePreviewScreen
import com.quizzgame.feature.gamemode.mobile.presentation.GameModeSelectionState
import com.quizzgame.feature.gamemode.mobile.ui.GameModeSelectionContent

@Preview(locale = "ru", widthDp = 390, heightDp = 844)
@Preview(locale = "en", widthDp = 360, heightDp = 800, uiMode = 32, fontScale = 1.4f)
@Composable
internal fun MobileGameModeSelectionPreview(
    @PreviewParameter(GameModeSelectionPreviewProvider::class) state: GameModeSelectionState,
) {
    QuizzMobilePreviewScreen {
        GameModeSelectionContent(state, {}, {}, {})
    }
}
