package com.quizzgame.feature.gamemode.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzButton
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.designsystem.mobile.QuizzMobileSkeleton
import com.quizzgame.core.designsystem.mobile.QuizzStatusContent
import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.core.error.operation.ErrorOperationContext
import com.quizzgame.core.error.operation.OperationKind
import com.quizzgame.core.error.operation.RetrySafety
import com.quizzgame.core.error.policy.DefaultErrorDecisionPolicy
import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.presentation.ErrorSurface
import com.quizzgame.core.error.ui.mobile.components.QuizzMobileErrorFullScreen
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.media.quizzAccessDateTime
import com.quizzgame.core.ui.quizzSkeleton
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.tokens.QuizzCatalogDimensions
import com.quizzgame.feature.gamemode.mobile.R
import com.quizzgame.shared.catalog.domain.entity.ModeAccess
import com.quizzgame.shared.catalog.domain.entity.ModeAccessStatus

@Composable
internal fun ModeSkeleton() {
    QuizzMobileSkeleton(stringResource(R.string.game_mode_loading)) {
        Column(
            Modifier.widthIn(max = QuizzMobileLayout.contentWidth).fillMaxSize()
                .padding(horizontal = QuizzMobileLayout.pageGutter, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.fillMaxWidth().aspectRatio(QuizzCatalogDimensions.compactHeroAspectRatio).quizzSkeleton())
            Box(Modifier.fillMaxWidth(0.7f).height(28.dp).quizzSkeleton())
            Box(Modifier.fillMaxWidth(0.34f).height(16.dp).quizzSkeleton())
            repeat(2) {
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(44.dp).quizzSkeleton())
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.fillMaxWidth(0.7f).height(20.dp).quizzSkeleton())
                        Box(Modifier.fillMaxWidth(0.54f).height(16.dp).quizzSkeleton())
                    }
                }
            }
        }
    }
}

@Composable
internal fun ModeLoadError(failure: AppFailure, onRetry: () -> Unit) {
    val context = ErrorOperationContext(OperationKind.INITIAL_LOAD, false, RetrySafety.SAFE_TO_REPEAT)
    val spec = DefaultErrorDecisionPolicy().decide(failure, context)
    QuizzMobileErrorFullScreen(
        spec.copy(surface = ErrorSurface.BLOCKING, actions = listOf(ErrorActionKind.RETRY)),
        onAction = { onRetry() },
    )
}

@Composable
internal fun ModeEmpty(onRetry: () -> Unit) {
    QuizzStatusContent(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        icon = QuizzStatusIcon.CATALOG,
        actions = { QuizzButton(onRetry) { Text(stringResource(R.string.game_mode_retry)) } },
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
