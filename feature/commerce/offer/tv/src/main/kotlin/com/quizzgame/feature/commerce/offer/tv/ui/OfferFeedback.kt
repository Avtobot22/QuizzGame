package com.quizzgame.feature.commerce.offer.tv.ui

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvButton
import com.quizzgame.core.designsystem.tv.QuizzTvNoticeBanner
import com.quizzgame.core.designsystem.tv.QuizzTvStatusContent
import com.quizzgame.core.error.operation.ErrorOperationContext
import com.quizzgame.core.error.operation.OperationKind
import com.quizzgame.core.error.operation.RetrySafety
import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.presentation.ErrorSurface
import com.quizzgame.core.error.ui.tv.components.QuizzTvErrorFullScreen
import com.quizzgame.core.error.ui.tv.policy.TvErrorDecisionPolicy
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.core.ui.status.QuizzNoticeTone
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.feature.commerce.offer.tv.R
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.presentation.messageResource

@Composable
internal fun OfferUnavailable(problem: CommerceResult.Failure?, onReload: () -> Unit, onSignIn: () -> Unit) {
    val cause = problem?.failure
    if (problem?.issue == CommerceIssue.NETWORK && cause != null) {
        val context = ErrorOperationContext(OperationKind.INITIAL_LOAD, false, RetrySafety.SAFE_TO_REPEAT)
        val spec = TvErrorDecisionPolicy().decide(cause, context)
        QuizzTvErrorFullScreen(
            spec.copy(surface = ErrorSurface.BLOCKING, actions = listOf(ErrorActionKind.RETRY)),
            onAction = { onReload() },
        )
    } else {
        OfferAvailabilityMessage(problem, onReload, onSignIn)
    }
}

@Composable
private fun OfferAvailabilityMessage(problem: CommerceResult.Failure?, onReload: () -> Unit, onSignIn: () -> Unit) {
    val auth = problem?.issue == CommerceIssue.SIGN_IN
    val action = if (auth) R.string.commerce_sign_in else R.string.commerce_retry
    val focus = remember { FocusRequester() }
    TvEntryFocus(focus)
    QuizzTvStatusContent(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        icon = if (auth) QuizzStatusIcon.AUTH else QuizzStatusIcon.CATALOG,
        actions = {
            QuizzTvButton(
                onClick = if (auth) onSignIn else onReload,
                modifier = Modifier.focusRequester(focus),
            ) { Text(stringResource(action)) }
        },
    ) {
        Text(stringResource(R.string.commerce_no_offers_title), style = MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(problem?.issue?.messageResource() ?: R.string.commerce_no_offers),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun OfferInlineProblem(problem: CommerceResult.Failure, onSignIn: () -> Unit) {
    val auth = problem.issue == CommerceIssue.SIGN_IN
    QuizzTvNoticeBanner(
        tone = if (auth) QuizzNoticeTone.INFORMATION else QuizzNoticeTone.ERROR,
        icon = if (auth) QuizzStatusIcon.AUTH else QuizzStatusIcon.GENERIC,
        actions = {
            if (auth) {
                QuizzTvButton(onSignIn) { Text(stringResource(R.string.commerce_sign_in)) }
            }
        },
    ) {
        Text(stringResource(problem.issue.messageResource()), style = MaterialTheme.typography.bodyMedium)
    }
}
