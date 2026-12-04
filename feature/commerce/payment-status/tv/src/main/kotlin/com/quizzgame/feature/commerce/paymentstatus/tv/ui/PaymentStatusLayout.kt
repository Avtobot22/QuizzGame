package com.quizzgame.feature.commerce.paymentstatus.tv.ui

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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvPageHeader
import com.quizzgame.core.designsystem.tv.QuizzTvScreenScaffold
import com.quizzgame.core.error.operation.ErrorOperationContext
import com.quizzgame.core.error.operation.OperationKind
import com.quizzgame.core.error.operation.RetrySafety
import com.quizzgame.core.error.ui.common.presentation.errorUiModel
import com.quizzgame.core.error.ui.tv.policy.TvErrorDecisionPolicy
import com.quizzgame.core.ui.tokens.QuizzTvLayout
import com.quizzgame.feature.commerce.paymentstatus.tv.ui.tags.TvPaymentStatusTags
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.presentation.messageResource

@Composable
internal fun PaymentStatusLayout(title: String, onBack: (() -> Unit)?, content: @Composable () -> Unit) {
    QuizzTvScreenScaffold(topBar = {
        PaymentStatusHeader(title, onBack)
    }) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                .padding(horizontal = QuizzTvLayout.screenInset.dp, vertical = 16.dp)
                .testTag(TvPaymentStatusTags.CONTENT),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Composable
private fun PaymentStatusHeader(title: String, onBack: (() -> Unit)?) {
    if (onBack != null) {
        QuizzTvPageHeader(
            title,
            onBack,
            backModifier = Modifier.testTag(TvPaymentStatusTags.BACK),
        )
    } else {
        Text(
            title,
            Modifier.padding(horizontal = QuizzTvLayout.screenInset.dp).semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
        )
    }
}

@Composable
internal fun orderProblemMessage(failure: CommerceResult.Failure): String {
    val generic = failure.failure
    return if (failure.issue == CommerceIssue.NETWORK && generic != null) {
        val context = ErrorOperationContext(OperationKind.INITIAL_LOAD, false, RetrySafety.SAFE_TO_REPEAT)
        errorUiModel(TvErrorDecisionPolicy().decide(generic, context)).title
    } else {
        stringResource(failure.issue.messageResource())
    }
}
