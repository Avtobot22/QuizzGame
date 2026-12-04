package com.quizzgame.feature.library.tv.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.quizzgame.core.designsystem.tv.preview.QuizzTvPreviewScreen
import com.quizzgame.feature.library.tv.presentation.TvLibraryState
import com.quizzgame.feature.library.tv.ui.TvLibraryContent

@Preview(name = "Библиотека ТВ", locale = "ru", widthDp = 960, heightDp = 540)
@Composable
internal fun TvLibraryPreview(
    @PreviewParameter(TvLibraryPreviewProvider::class) state: TvLibraryState,
) {
    QuizzTvPreviewScreen {
        TvLibraryContent(state, {}, {}, {})
    }
}
