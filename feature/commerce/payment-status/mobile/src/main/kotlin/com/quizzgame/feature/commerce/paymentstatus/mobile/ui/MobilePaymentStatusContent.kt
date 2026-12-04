package com.quizzgame.feature.commerce.paymentstatus.mobile.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzButton
import com.quizzgame.core.designsystem.mobile.QuizzButtonStyle
import com.quizzgame.core.designsystem.mobile.QuizzStatusContent
import com.quizzgame.core.error.operation.ErrorOperationContext
import com.quizzgame.core.error.operation.OperationKind
import com.quizzgame.core.error.operation.RetrySafety
import com.quizzgame.core.error.policy.DefaultErrorDecisionPolicy
import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.presentation.ErrorSurface
import com.quizzgame.core.error.ui.mobile.components.QuizzMobileErrorFullScreen
import com.quizzgame.core.ui.status.QuizzNoticeTone
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.feature.commerce.paymentstatus.mobile.R
import com.quizzgame.feature.commerce.paymentstatus.mobile.presentation.MobilePaymentStatusIntent
import com.quizzgame.feature.commerce.paymentstatus.mobile.presentation.MobilePaymentStatusState
import com.quizzgame.feature.commerce.paymentstatus.mobile.ui.tags.MobilePaymentStatusTags
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.OrderPhase

@Composable
internal fun MobilePaymentStatusContent(
    state: MobilePaymentStatusState,
    onIntent: (MobilePaymentStatusIntent) -> Unit,
    onBack: () -> Unit,
) {
    val response = state.response
    val order = (response as? CommerceResult.Success)?.value
    val status = order?.phase.statusAppearance()
    val problem = response as? CommerceResult.Failure
    val cause = problem?.failure
    if (problem?.issue == CommerceIssue.NETWORK && cause != null) {
        val context = ErrorOperationContext(OperationKind.INITIAL_LOAD, false, RetrySafety.SAFE_TO_REPEAT)
        val spec = DefaultErrorDecisionPolicy().decide(cause, context)
        QuizzMobileErrorFullScreen(
            spec.copy(
                surface = ErrorSurface.BLOCKING,
                actions = listOf(ErrorActionKind.RETRY, ErrorActionKind.GO_BACK),
            ),
            onAction = { action ->
                if (action == ErrorActionKind.RETRY) onIntent(MobilePaymentStatusIntent.Check) else onBack()
            },
            enabled = !state.checking,
        )
        return
    }
    PaymentStatusLayout(stringResource(R.string.commerce_title_payment), onBack) {
        QuizzStatusContent(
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
    onIntent: (MobilePaymentStatusIntent) -> Unit,
    onBack: () -> Unit,
) {
    when {
        phase == OrderPhase.FULFILLED -> QuizzButton({ onIntent(MobilePaymentStatusIntent.OpenModes) }) {
            Text(stringResource(R.string.commerce_title_modes))
        }
        phase == null || phase.needsRecovery -> QuizzButton(
            { onIntent(MobilePaymentStatusIntent.Check) },
            Modifier.testTag(MobilePaymentStatusTags.CHECK_STATUS),
            enabled = !checking,
        ) {
            if (checking) {
                CircularProgressIndicator(
                    Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = LocalContentColor.current,
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.commerce_checking))
            } else {
                Text(stringResource(R.string.commerce_check))
            }
        }
        else -> QuizzButton(onBack, style = QuizzButtonStyle.TONAL) {
            Text(stringResource(R.string.commerce_return_offers))
        }
    }
}
