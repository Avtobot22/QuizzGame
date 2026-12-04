package com.quizzgame.feature.commerce.paymentstatus.mobile.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.quizzgame.core.designsystem.mobile.preview.QuizzMobilePreviewScreen
import com.quizzgame.feature.commerce.paymentstatus.mobile.presentation.MobilePaymentStatusState
import com.quizzgame.feature.commerce.paymentstatus.mobile.ui.MobilePaymentStatusContent

@Preview(locale = "ru")
@Composable
internal fun MobilePaymentStatusPreview(
    @PreviewParameter(MobilePaymentStatusPreviewProvider::class) state: MobilePaymentStatusState,
) {
    QuizzMobilePreviewScreen {
        MobilePaymentStatusContent(state, {}, {})
    }
}
