package com.quizzgame.feature.game.mobile.ui.preview

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.quizzgame.core.designsystem.mobile.preview.QuizzMobilePreviewScreen
import com.quizzgame.feature.game.mobile.ui.MobileGameContent
import com.quizzgame.shared.game.presentation.GameUiState

@Preview(name = "Телефон", widthDp = 390, heightDp = 844, locale = "ru", showBackground = true)
@Preview(
    name = "Узкий экран, крупный текст",
    widthDp = 320,
    heightDp = 720,
    locale = "ru",
    fontScale = 1.3f,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
)
@Composable
private fun MobileGamePreview(@PreviewParameter(MobileGamePreviewProvider::class) state: GameUiState) {
    QuizzMobilePreviewScreen { MobileGameContent(state, {}, {}) }
}
