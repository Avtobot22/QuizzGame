package com.quizzgame.feature.gamemode.tv.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvButton
import com.quizzgame.core.designsystem.tv.QuizzTvNoticeBanner
import com.quizzgame.core.designsystem.tv.QuizzTvSkeleton
import com.quizzgame.core.designsystem.tv.QuizzTvStatusContent
import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.core.error.operation.ErrorOperationContext
import com.quizzgame.core.error.operation.OperationKind
import com.quizzgame.core.error.operation.RetrySafety
import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.presentation.ErrorSurface
import com.quizzgame.core.error.ui.common.presentation.errorUiModel
import com.quizzgame.core.error.ui.tv.components.QuizzTvErrorFullScreen
import com.quizzgame.core.error.ui.tv.policy.TvErrorDecisionPolicy
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.media.quizzAccessDateTime
import com.quizzgame.core.ui.quizzSkeleton
import com.quizzgame.core.ui.status.QuizzNoticeTone
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.tokens.QuizzTvLayout
import com.quizzgame.feature.gamemode.tv.R
import com.quizzgame.feature.gamemode.tv.presentation.TvModeHostState
import com.quizzgame.shared.catalog.domain.entity.ModeAccess
import com.quizzgame.shared.catalog.domain.entity.ModeAccessStatus
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue

@Composable
internal fun ModeSkeleton() {
    QuizzTvSkeleton(stringResource(R.string.game_mode_loading)) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = QuizzTvLayout.screenInset.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.fillMaxWidth().aspectRatio(4f).quizzSkeleton(MaterialTheme.shapes.large))
            Box(Modifier.fillMaxWidth(0.45f).height(32.dp).quizzSkeleton())
            repeat(2) {
                Box(Modifier.fillMaxWidth().height(88.dp).quizzSkeleton(MaterialTheme.shapes.large))
            }
        }
    }
}

@Composable
internal fun ModeLoadError(failure: AppFailure, onRetry: () -> Unit) {
    val context = ErrorOperationContext(OperationKind.INITIAL_LOAD, false, RetrySafety.SAFE_TO_REPEAT)
    val spec = TvErrorDecisionPolicy().decide(failure, context)
    QuizzTvErrorFullScreen(
        spec.copy(surface = ErrorSurface.BLOCKING, actions = listOf(ErrorActionKind.RETRY)),
        onAction = { onRetry() },
    )
}

@Composable
internal fun ModeEmpty(onRetry: () -> Unit) {
    val retryFocus = remember { FocusRequester() }
    TvEntryFocus(retryFocus)
    QuizzTvStatusContent(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        icon = QuizzStatusIcon.CATALOG,
        actions = {
            QuizzTvButton(onRetry, Modifier.focusRequester(retryFocus)) {
                Text(stringResource(R.string.game_mode_retry))
            }
        },
    ) {
        Text(
            stringResource(R.string.game_mode_no_modes),
            style = MaterialTheme.typography.titleLarge,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

@Composable
internal fun ModeAccessLabel(access: ModeAccess, available: Boolean) {
    val colors = MaterialTheme.colorScheme
    val status = if (available) access.status else ModeAccessStatus.UNAVAILABLE
    val label = modeAccessLabel(access, available)
    val icon = when (status) {
        ModeAccessStatus.FREE, ModeAccessStatus.OWNED -> QuizzStatusIcon.CHECK
        ModeAccessStatus.RENTAL_READY, ModeAccessStatus.RENTAL_ACTIVE, ModeAccessStatus.RENTAL_EXPIRED ->
            QuizzStatusIcon.CLOCK
        ModeAccessStatus.PURCHASE_REQUIRED -> QuizzStatusIcon.LOCK
        else -> QuizzStatusIcon.GENERIC
    }
    val tint = if (status == ModeAccessStatus.OWNED) colors.primary else colors.onSurfaceVariant
    QuizzIconLabel(icon.resource, iconSize = 14.dp, tint = tint) {
        Text(label, color = tint, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun modeAccessLabel(access: ModeAccess, available: Boolean): String =
    when (if (available) access.status else ModeAccessStatus.UNAVAILABLE) {
        ModeAccessStatus.FREE -> stringResource(R.string.game_mode_free)
        ModeAccessStatus.OWNED -> stringResource(R.string.game_mode_open)
        ModeAccessStatus.RENTAL_READY -> access.activateBefore?.let {
            stringResource(R.string.game_mode_rental_activate, quizzAccessDateTime(it))
        } ?: stringResource(R.string.game_mode_rental_ready)
        ModeAccessStatus.RENTAL_ACTIVE -> access.expiresAt?.let {
            stringResource(R.string.game_mode_rental_until, quizzAccessDateTime(it))
        } ?: stringResource(R.string.game_mode_unavailable)
        ModeAccessStatus.RENTAL_EXPIRED -> stringResource(R.string.game_mode_rental_expired)
        ModeAccessStatus.PURCHASE_REQUIRED -> stringResource(R.string.game_mode_requires_access)
        ModeAccessStatus.UNAVAILABLE, ModeAccessStatus.UNKNOWN -> stringResource(R.string.game_mode_unavailable)
    }

@Composable
internal fun TvModeHostFeedback(host: TvModeHostState, onResume: () -> Unit) {
    if (host.activeRoom != null) QuizzTvButton(onResume) { Text(stringResource(R.string.game_mode_resume)) }
    val problem = host.problem ?: return
    val message = run {
        val failure = problem.failure
        if (failure != null) {
            val context = ErrorOperationContext(OperationKind.USER_COMMAND, true, RetrySafety.SAFE_TO_REPEAT)
            errorUiModel(TvErrorDecisionPolicy().decide(failure, context)).title
        } else {
            val label = if (problem.issue == CommerceIssue.SIGN_IN) {
                R.string.game_mode_host_auth
            } else {
                R.string.game_mode_unavailable
            }
            stringResource(label)
        }
    }
    QuizzTvNoticeBanner(tone = QuizzNoticeTone.ERROR, icon = QuizzStatusIcon.GENERIC) {
        Text(message, style = MaterialTheme.typography.bodyLarge)
    }
}
