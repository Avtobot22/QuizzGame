package com.quizzgame.feature.library.mobile.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.quizzgame.core.designsystem.mobile.QuizzButton
import com.quizzgame.core.designsystem.mobile.QuizzStatusContent
import com.quizzgame.core.error.operation.ErrorOperationContext
import com.quizzgame.core.error.operation.OperationKind
import com.quizzgame.core.error.operation.RetrySafety
import com.quizzgame.core.error.policy.DefaultErrorDecisionPolicy
import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.presentation.ErrorSurface
import com.quizzgame.core.error.ui.common.presentation.errorUiModel
import com.quizzgame.core.error.ui.mobile.components.QuizzMobileErrorFullScreen
import com.quizzgame.core.ui.status.QuizzNoticeTone
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.feature.library.mobile.R
import com.quizzgame.feature.library.mobile.ui.tags.MobileLibraryTags
import com.quizzgame.shared.library.domain.entity.LibraryFailure

@Composable
internal fun LibrarySignIn(onSignIn: () -> Unit) {
    LibraryStatus(
        stringResource(R.string.library_sign_in_title),
        stringResource(R.string.library_sign_in_description),
        QuizzStatusIcon.AUTH,
    ) {
        QuizzButton(onSignIn, Modifier.testTag(MobileLibraryTags.SIGN_IN)) {
            Text(stringResource(R.string.library_sign_in))
        }
    }
}

@Composable
internal fun LibraryEmpty(onCatalog: () -> Unit) {
    LibraryStatus(
        stringResource(R.string.library_empty_title),
        stringResource(R.string.library_empty),
        QuizzStatusIcon.LIBRARY,
        action = {
            QuizzButton(onCatalog) { Text(stringResource(R.string.library_catalog)) }
        },
    )
}

@Composable
internal fun LibraryLoadFailure(reason: LibraryFailure, onRetry: () -> Unit) {
    if (reason is LibraryFailure.Service && reason.cause != null) {
        val context = ErrorOperationContext(OperationKind.INITIAL_LOAD, false, RetrySafety.SAFE_TO_REPEAT)
        val spec = DefaultErrorDecisionPolicy().decide(checkNotNull(reason.cause), context)
        QuizzMobileErrorFullScreen(
            spec.copy(surface = ErrorSurface.BLOCKING, actions = listOf(ErrorActionKind.RETRY)),
            onAction = { onRetry() },
        )
        return
    }
    LibraryStatus(
        stringResource(R.string.library_load_failed_title),
        libraryProblemMessage(reason),
        QuizzStatusIcon.GENERIC,
        QuizzNoticeTone.ERROR,
    ) {
        QuizzButton(onRetry) { Text(stringResource(R.string.library_reload)) }
    }
}

@Composable
private fun LibraryStatus(
    title: String,
    description: String,
    icon: QuizzStatusIcon,
    tone: QuizzNoticeTone = QuizzNoticeTone.INFORMATION,
    action: @Composable () -> Unit,
) {
    QuizzStatusContent(tone = tone, icon = icon, actions = action) {
        Text(
            title,
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Text(
            description,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun libraryProblemMessage(reason: LibraryFailure): String {
    val context = ErrorOperationContext(OperationKind.INITIAL_LOAD, false, RetrySafety.SAFE_TO_REPEAT)
    return when (reason) {
        LibraryFailure.SignInRequired -> stringResource(R.string.library_sign_in_description)
        LibraryFailure.Unavailable -> stringResource(R.string.library_unavailable)
        LibraryFailure.AccountConflict -> stringResource(R.string.library_account_conflict)
        is LibraryFailure.Service -> reason.cause?.let {
            errorUiModel(DefaultErrorDecisionPolicy().decide(it, context)).title
        } ?: stringResource(R.string.library_load_failed)
    }
}
