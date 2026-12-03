package com.quizzgame.feature.commerce.paymentstatus.tv.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.quizzgame.core.designsystem.tv.preview.QuizzTvPreviewScreen
import com.quizzgame.feature.commerce.paymentstatus.tv.presentation.TvPaymentStatusState
import com.quizzgame.feature.commerce.paymentstatus.tv.ui.TvPaymentStatusContent

@Preview(locale = "ru", widthDp = 960, heightDp = 540)
@Composable
internal fun TvPaymentStatusPreview(
    @PreviewParameter(TvPaymentStatusPreviewProvider::class) state: TvPaymentStatusState,
) {
    QuizzTvPreviewScreen {
        TvPaymentStatusContent(state, {}, {})
    }
}
