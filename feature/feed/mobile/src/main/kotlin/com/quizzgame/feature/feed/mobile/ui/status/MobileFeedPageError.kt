package com.quizzgame.feature.feed.mobile.ui.status

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.core.error.operation.ErrorOperationContext
import com.quizzgame.core.error.operation.OperationKind
import com.quizzgame.core.error.operation.RetrySafety
import com.quizzgame.core.error.policy.DefaultErrorDecisionPolicy
import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.ui.mobile.components.QuizzMobileErrorBanner
import com.quizzgame.core.error.ui.mobile.components.QuizzMobileErrorFullScreen
import com.quizzgame.feature.feed.mobile.ui.tags.MobileFeedTags
import com.quizzgame.shared.feed.domain.entity.FeedPagingException

@Composable
internal fun MobileFeedPageError(
    error: Throwable,
    hasContent: Boolean,
    onRetry: () -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String = MobileFeedTags.ERROR,
    cardSlot: Boolean = false,
) {
    val failure = (error as? FeedPagingException)?.failure ?: AppFailure.InvalidServerData
    val spec = DefaultErrorDecisionPolicy().decide(
        failure,
        ErrorOperationContext(OperationKind.USER_REFRESH, hasContent, RetrySafety.SAFE_TO_REPEAT),
    ).let { it.copy(actions = it.actions.filterNot { action -> action == ErrorActionKind.DISMISS }) }
    val onAction: (ErrorActionKind) -> Unit = { action ->
        when (action) {
            ErrorActionKind.RETRY -> onRetry()
            ErrorActionKind.SIGN_IN -> onSignIn()
            else -> Unit
        }
    }
    if (hasContent) {
        QuizzMobileErrorBanner(
            spec,
            onAction,
            modifier.testTag(tag),
            compact = cardSlot,
            preferInlineAction = !cardSlot,
        )
    } else {
        QuizzMobileErrorFullScreen(spec, onAction, modifier.testTag(tag))
    }
}
