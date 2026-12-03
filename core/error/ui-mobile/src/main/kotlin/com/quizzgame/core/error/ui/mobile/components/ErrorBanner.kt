package com.quizzgame.core.error.ui.mobile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.designsystem.mobile.QuizzMobileTheme
import com.quizzgame.core.designsystem.mobile.QuizzNoticeAction
import com.quizzgame.core.designsystem.mobile.QuizzNoticeBanner
import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.presentation.ErrorCopyKey
import com.quizzgame.core.error.presentation.ErrorPresentationSpec
import com.quizzgame.core.error.presentation.ErrorSurface
import com.quizzgame.core.error.ui.common.presentation.ErrorUiAction
import com.quizzgame.core.error.ui.common.presentation.ErrorUiModel
import com.quizzgame.core.error.ui.common.presentation.errorUiModel
import com.quizzgame.core.error.ui.common.presentation.requireErrorSurface
import com.quizzgame.core.ui.status.QuizzNoticeTone
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.tokens.QuizzDimensions
import com.quizzgame.core.error.ui.common.R as ErrorR

@Composable
fun QuizzMobileErrorBanner(
    spec: ErrorPresentationSpec,
    onAction: (ErrorActionKind) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false,
    preferInlineAction: Boolean = false,
) {
    requireErrorSurface(spec, ErrorSurface.BANNER)
    val model = errorUiModel(spec)
    if (compact || (preferInlineAction && model.actions.size == 1)) {
        BoxWithConstraints(modifier, propagateMinConstraints = true) {
            val fontScale = LocalDensity.current.fontScale
            val showHint = compact && model.message == null && model.icon == QuizzStatusIcon.NETWORK &&
                minHeight >= 148.dp && maxWidth >= 200.dp && fontScale <= 1f
            val content = if (showHint) {
                model.copy(message = stringResource(ErrorR.string.quizz_error_card_network_hint))
            } else {
                model
            }
            MobileErrorNotice(
                content,
                onAction,
                Modifier,
                enabled,
                compact,
                inlineAction = !compact && maxWidth >= 300.dp && fontScale <= 1.25f,
            )
        }
    } else {
        MobileErrorNotice(model, onAction, modifier, enabled, compact)
    }
}

@Composable
internal fun MobileErrorNotice(
    model: ErrorUiModel,
    onAction: (ErrorActionKind) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    compact: Boolean,
    inlineAction: Boolean = false,
) {
    val trailingAction = model.actions.singleOrNull().takeIf { inlineAction }
    QuizzNoticeBanner(
        modifier,
        QuizzNoticeTone.ERROR,
        model.icon,
        compact = compact,
        trailing = trailingAction?.let { action -> { NoticeAction(action, enabled, onAction) } },
        actions = {
            if (trailingAction == null) NoticeActions(model, enabled, compact, onAction)
        },
    ) {
        if (compact || trailingAction != null) {
            val alignment = if (compact) TextAlign.Center else TextAlign.Start
            Text(model.title, style = MaterialTheme.typography.titleSmall, textAlign = alignment)
            model.message?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = alignment,
                )
            }
        } else {
            ErrorCopy(model)
        }
    }
}

@Composable
private fun NoticeActions(
    model: ErrorUiModel,
    enabled: Boolean,
    centered: Boolean,
    onAction: (ErrorActionKind) -> Unit,
) {
    if (model.actions.isEmpty()) return
    val alignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    FlowRow(
        modifier = if (centered) Modifier.fillMaxWidth() else Modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp, alignment),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        model.actions.forEach { NoticeAction(it, enabled, onAction) }
    }
}

@Composable
private fun NoticeAction(action: ErrorUiAction, enabled: Boolean, onAction: (ErrorActionKind) -> Unit) {
    if (action.kind == ErrorActionKind.RETRY || action.kind == ErrorActionKind.CONFIRM_RETRY) {
        QuizzNoticeAction(action.label, QuizzStatusIcon.SYNC, { onAction(action.kind) }, enabled = enabled)
    } else {
        TextButton(
            onClick = { onAction(action.kind) },
            modifier = Modifier.sizeIn(
                minWidth = QuizzDimensions.mobileMinTouchDp.dp,
                minHeight = QuizzDimensions.mobileMinTouchDp.dp,
            ),
            enabled = enabled,
            contentPadding = PaddingValues(end = 8.dp),
        ) { Text(action.label) }
    }
}

@Preview(name = "Карточка каталога", locale = "ru", showBackground = true, widthDp = 360)
@Composable
private fun BannerPreview() {
    QuizzMobileTheme {
        QuizzMobileErrorBanner(
            spec = ErrorPresentationSpec(
                surface = ErrorSurface.BANNER,
                title = ErrorCopyKey.CONNECTION_PROBLEM,
                actions = listOf(ErrorActionKind.RETRY),
            ),
            onAction = {},
            modifier = Modifier.width(QuizzMobileLayout.railCardWidth).heightIn(min = 154.dp),
            compact = true,
        )
    }
}
