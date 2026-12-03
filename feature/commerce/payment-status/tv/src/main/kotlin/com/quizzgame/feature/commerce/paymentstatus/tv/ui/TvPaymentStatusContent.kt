package com.quizzgame.feature.commerce.paymentstatus.tv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvButton
import com.quizzgame.core.designsystem.tv.QuizzTvButtonStyle
import com.quizzgame.core.designsystem.tv.QuizzTvStatusContent
import com.quizzgame.core.error.operation.ErrorOperationContext
import com.quizzgame.core.error.operation.OperationKind
import com.quizzgame.core.error.operation.RetrySafety
import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.presentation.ErrorSurface
import com.quizzgame.core.error.ui.tv.components.QuizzTvErrorFullScreen
import com.quizzgame.core.error.ui.tv.policy.TvErrorDecisionPolicy
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.status.QuizzNoticeTone
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.feature.commerce.paymentstatus.tv.R
import com.quizzgame.feature.commerce.paymentstatus.tv.presentation.TvPaymentStatusIntent
import com.quizzgame.feature.commerce.paymentstatus.tv.presentation.TvPaymentStatusState
import com.quizzgame.feature.commerce.paymentstatus.tv.ui.tags.TvPaymentStatusTags
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.OrderPhase

@Composable
internal fun TvPaymentStatusContent(
    state: TvPaymentStatusState,
    onIntent: (TvPaymentStatusIntent) -> Unit,
    onBack: () -> Unit,
) {
    val response = state.response
    val order = (response as? CommerceResult.Success)?.value
    val status = order?.phase.statusAppearance()
    val problem = response as? CommerceResult.Failure
    val cause = problem?.failure
    if (problem?.issue == CommerceIssue.NETWORK && cause != null) {
        val context = ErrorOperationContext(OperationKind.INITIAL_LOAD, false, RetrySafety.SAFE_TO_REPEAT)
        val spec = TvErrorDecisionPolicy().decide(cause, context)
        QuizzTvErrorFullScreen(
            spec.copy(
                surface = ErrorSurface.BLOCKING,
                actions = listOf(ErrorActionKind.RETRY, ErrorActionKind.GO_BACK),
            ),
            onAction = { action ->
                if (action == ErrorActionKind.RETRY) onIntent(TvPaymentStatusIntent.Check) else onBack()
            },
            enabled = !state.checking,
        )
        return
    }
    PaymentStatusLayout(stringResource(R.string.commerce_title_payment), onBack) {
        QuizzTvStatusContent(
            tone = if (problem != null) QuizzNoticeTone.ERROR else status.tone,
            icon = if (problem != null) QuizzStatusIcon.GENERIC else status.icon,
            actions = {
                PaymentAction(order?.phase, state.checking, onIntent, onBack)
            },
        ) {
            Text(
                stringResource(if (problem != null) R.string.commerce_status_unavailable else status.title),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                if (problem != null) orderProblemMessage(problem) else stringResource(status.description),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun PaymentAction(
    phase: OrderPhase?,
    checking: Boolean,
    onIntent: (TvPaymentStatusIntent) -> Unit,
    onBack: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    val modifier = Modifier.focusRequester(focus)
    TvEntryFocus(focus, !checking)
    when {
        phase == OrderPhase.FULFILLED -> QuizzTvButton({ onIntent(TvPaymentStatusIntent.OpenModes) }, modifier) {
            Text(stringResource(R.string.commerce_title_modes))
        }
        phase == null || phase.needsRecovery -> QuizzTvButton(
            { onIntent(TvPaymentStatusIntent.Check) },
            modifier.testTag(TvPaymentStatusTags.CHECK_STATUS),
            enabled = !checking,
        ) {
            if (checking) {
                QuizzIconLabel(
                    QuizzStatusIcon.SYNC.resource,
                    iconSize = 18.dp,
                    tint = LocalContentColor.current,
                ) { Text(stringResource(R.string.commerce_checking)) }
            } else {
                Text(stringResource(R.string.commerce_check))
            }
        }
        else -> QuizzTvButton(onBack, modifier, style = QuizzTvButtonStyle.SECONDARY) {
            Text(stringResource(R.string.commerce_return_offers))
        }
    }
}
