package com.quizzgame.feature.commerce.offer.tv.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.quizzgame.core.designsystem.tv.preview.QuizzTvPreviewScreen
import com.quizzgame.feature.commerce.offer.tv.presentation.TvOfferState
import com.quizzgame.feature.commerce.offer.tv.ui.OfferContent

@Preview(locale = "ru", widthDp = 960, heightDp = 540)
@Composable
internal fun TvOfferPreview(@PreviewParameter(TvOfferPreviewProvider::class) state: TvOfferState) {
    QuizzTvPreviewScreen {
        OfferContent(state, "С друзьями", {}, {}, {}, quizTitle = "Космос") {}
    }
}
