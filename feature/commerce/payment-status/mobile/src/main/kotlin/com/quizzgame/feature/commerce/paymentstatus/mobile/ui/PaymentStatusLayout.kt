package com.quizzgame.feature.commerce.paymentstatus.mobile.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.designsystem.mobile.QuizzScreenScaffold
import com.quizzgame.core.designsystem.mobile.QuizzTopBar
import com.quizzgame.core.error.operation.ErrorOperationContext
import com.quizzgame.core.error.operation.OperationKind
import com.quizzgame.core.error.operation.RetrySafety
import com.quizzgame.core.error.policy.DefaultErrorDecisionPolicy
import com.quizzgame.core.error.ui.common.presentation.errorUiModel
import com.quizzgame.feature.commerce.paymentstatus.mobile.ui.tags.MobilePaymentStatusTags
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.presentation.messageResource

@Composable
internal fun PaymentStatusLayout(title: String, onBack: (() -> Unit)?, content: @Composable () -> Unit) {
    QuizzScreenScaffold(topBar = {
        QuizzTopBar(title, onBack = onBack)
    }) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                .padding(horizontal = QuizzMobileLayout.pageGutter, vertical = 16.dp)
                .testTag(MobilePaymentStatusTags.CONTENT),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Composable
internal fun orderProblemMessage(failure: CommerceResult.Failure): String {
    val generic = failure.failure
    return if (failure.issue == CommerceIssue.NETWORK && generic != null) {
        val context = ErrorOperationContext(OperationKind.INITIAL_LOAD, false, RetrySafety.SAFE_TO_REPEAT)
        errorUiModel(DefaultErrorDecisionPolicy().decide(generic, context)).title
    } else {
        stringResource(failure.issue.messageResource())
    }
}
