package com.quizzgame.feature.room.mobile.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.quizzgame.core.designsystem.mobile.QuizzButton
import com.quizzgame.core.designsystem.mobile.QuizzButtonStyle
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.designsystem.mobile.QuizzMobileTheme
import com.quizzgame.core.designsystem.mobile.media.LocalMobileMediaLoader
import com.quizzgame.core.designsystem.mobile.media.themeColor
import com.quizzgame.core.error.operation.ErrorOperationContext
import com.quizzgame.core.error.operation.OperationKind
import com.quizzgame.core.error.operation.RetrySafety
import com.quizzgame.core.error.policy.DefaultErrorDecisionPolicy
import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.ui.common.presentation.errorUiModel
import com.quizzgame.core.ui.media.GameTransition
import com.quizzgame.core.ui.media.GameTransitionStatus
import com.quizzgame.core.ui.tokens.QuizzPalette
import com.quizzgame.feature.room.mobile.R
import com.quizzgame.feature.room.mobile.presentation.MobileLobbyIntent
import com.quizzgame.feature.room.mobile.presentation.MobileLobbyState
import com.quizzgame.feature.room.mobile.ui.tags.MobileLobbyTags
import com.quizzgame.shared.room.domain.entity.session.RoomStreamState
import com.quizzgame.shared.room.presentation.RoomTransitionStage

@Composable
internal fun MobileLobbyLaunch(
    state: MobileLobbyState,
    stage: RoomTransitionStage,
    onBack: () -> Unit,
    onIntent: (MobileLobbyIntent) -> Unit,
) {
    LightSystemBarIcons()
    QuizzMobileTheme(darkTheme = true) {
        val failure = state.loadError()
        val cover = state.gameInfo?.cover
        GameTransition(
            title = state.entry?.title,
            artwork = cover,
            mediaLoader = LocalMobileMediaLoader.current,
            tint = cover?.presentation?.tint.themeColor(QuizzPalette.primary30),
            status = transitionStatus(state, stage, failure?.message),
            contentPadding = PaddingValues(horizontal = QuizzMobileLayout.pageGutter, vertical = 24.dp),
            modifier = Modifier.testTag(MobileLobbyTags.ROOT),
            actions = {
                if (!state.exiting) TransitionActions(state, failure?.retry, onBack, onIntent)
            },
            notice = {
                if (state.exitError != null) {
                    state.notice()?.let { notice ->
                        MobileLobbyNotice(notice, onRetry = { onIntent(MobileLobbyIntent.RetryCommand) })
                    }
                }
            },
        )
    }
}

@Composable
private fun TransitionActions(
    state: MobileLobbyState,
    retry: String?,
    onBack: () -> Unit,
    onIntent: (MobileLobbyIntent) -> Unit,
) {
    Column {
        if (retry != null && state.exitError == null) {
            QuizzButton({ onIntent(MobileLobbyIntent.Retry) }, style = QuizzButtonStyle.TONAL) { Text(retry) }
        }
        if (state.exitError != null) {
            QuizzButton({ onIntent(MobileLobbyIntent.DismissCommandError) }, style = QuizzButtonStyle.TEXT) {
                Text(stringResource(R.string.room_stay))
            }
        } else {
            QuizzButton(
                onBack,
                Modifier.testTag(MobileLobbyTags.EXIT),
                style = QuizzButtonStyle.TEXT,
                enabled = !state.sending,
            ) {
                Text(stringResource(if (state.self == null) R.string.room_to_play else R.string.room_leave))
            }
        }
    }
}

@Composable
private fun transitionStatus(
    state: MobileLobbyState,
    stage: RoomTransitionStage,
    errorMessage: String?,
): GameTransitionStatus? {
    if (state.exiting) return GameTransitionStatus(stringResource(R.string.room_leave_pending), inProgress = true)
    if (state.exitError != null) return null
    val detail = when (stage) {
        RoomTransitionStage.PREPARING -> stringResource(R.string.room_starting_description)
        RoomTransitionStage.STARTED -> stringResource(R.string.room_started_description)
        RoomTransitionStage.RECONNECTING -> stringResource(R.string.room_transition_reconnecting)
        RoomTransitionStage.UNAVAILABLE -> errorMessage ?: stringResource(R.string.room_open_from_play)
    }
    return GameTransitionStatus(stringResource(stage.label), detail, stage.inProgress)
}

private data class MobileLobbyLoadError(val message: String?, val retry: String?)

@Composable
private fun MobileLobbyState.loadError(): MobileLobbyLoadError? {
    val failure = (stream as? RoomStreamState.Failed)?.failure ?: return null
    val context = ErrorOperationContext(OperationKind.INITIAL_LOAD, false, RetrySafety.SAFE_TO_REPEAT)
    val model = errorUiModel(DefaultErrorDecisionPolicy().decide(failure.cause, context))
    return MobileLobbyLoadError(model.message, model.actions.firstOrNull { it.kind == ErrorActionKind.RETRY }?.label)
}

@Composable
private fun LightSystemBarIcons() {
    val window = LocalActivity.current?.window ?: return
    DisposableEffect(window) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        val lightStatus = controller.isAppearanceLightStatusBars
        val lightNavigation = controller.isAppearanceLightNavigationBars
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
        onDispose {
            controller.isAppearanceLightStatusBars = lightStatus
            controller.isAppearanceLightNavigationBars = lightNavigation
        }
    }
}
