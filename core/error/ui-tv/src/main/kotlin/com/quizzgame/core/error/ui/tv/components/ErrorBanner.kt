package com.quizzgame.core.error.ui.tv.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.tv.QuizzTvNoticeBanner
import com.quizzgame.core.designsystem.tv.QuizzTvTheme
import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.presentation.ErrorCopyKey
import com.quizzgame.core.error.presentation.ErrorPresentationSpec
import com.quizzgame.core.error.presentation.ErrorSurface
import com.quizzgame.core.error.ui.common.presentation.ErrorUiModel
import com.quizzgame.core.error.ui.common.presentation.errorUiModel
import com.quizzgame.core.error.ui.common.presentation.requireErrorSurface
import com.quizzgame.core.ui.status.QuizzNoticeTone

@Composable
fun QuizzTvErrorBanner(
    spec: ErrorPresentationSpec,
    onAction: (ErrorActionKind) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    preferInlineActions: Boolean = false,
) {
    requireErrorSurface(spec, ErrorSurface.BANNER)
    val model = errorUiModel(spec)
    val actions: @Composable () -> Unit = { ErrorActions(model, enabled, onAction, local = true) }
    if (preferInlineActions && model.actions.size in 1..2) {
        BoxWithConstraints(modifier) {
            val inline = maxWidth >= 640.dp && LocalDensity.current.fontScale <= 1.25f
            TvErrorBannerPanel(model, Modifier, actions, inline)
        }
    } else {
        TvErrorBannerPanel(model, modifier, actions)
    }
}

@Composable
private fun TvErrorBannerPanel(
    model: ErrorUiModel,
    modifier: Modifier,
    actions: @Composable () -> Unit,
    inline: Boolean = false,
) {
    QuizzTvNoticeBanner(
        modifier,
        QuizzNoticeTone.ERROR,
        model.icon,
        actions = if (inline) ({}) else actions,
        trailing = actions.takeIf { inline },
    ) {
        ErrorCopy(model)
    }
}

@Preview(name = "Banner", locale = "ru", showBackground = true, widthDp = 960)
@Composable
private fun BannerPreview() {
    QuizzTvTheme {
        QuizzTvErrorBanner(
            spec = ErrorPresentationSpec(
                surface = ErrorSurface.BANNER,
                title = ErrorCopyKey.CONNECTION_PROBLEM,
                actions = listOf(ErrorActionKind.RETRY, ErrorActionKind.DISMISS),
            ),
            onAction = {},
            preferInlineActions = true,
        )
    }
}
