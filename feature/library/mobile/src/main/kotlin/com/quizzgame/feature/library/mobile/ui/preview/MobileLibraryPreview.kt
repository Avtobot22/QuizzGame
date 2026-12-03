package com.quizzgame.feature.library.mobile.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.quizzgame.core.designsystem.mobile.preview.QuizzMobilePreviewScreen
import com.quizzgame.feature.library.mobile.presentation.MobileLibraryState
import com.quizzgame.feature.library.mobile.ui.MobileLibraryContent

@Preview(locale = "ru", widthDp = 390, heightDp = 844)
@Preview(locale = "en", widthDp = 360, heightDp = 800, uiMode = 32, fontScale = 1.4f)
@Composable
internal fun MobileLibraryPreview(
    @PreviewParameter(MobileLibraryPreviewProvider::class) state: MobileLibraryState,
) {
    QuizzMobilePreviewScreen {
        MobileLibraryContent(state, {}, {}, {})
    }
}
