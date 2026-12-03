package com.quizzgame.feature.room.tv.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvButton
import com.quizzgame.core.designsystem.tv.QuizzTvButtonStyle
import com.quizzgame.core.designsystem.tv.media.LocalTvMediaLoader
import com.quizzgame.core.designsystem.tv.media.themeColor
import com.quizzgame.core.error.operation.ErrorOperationContext
import com.quizzgame.core.error.operation.OperationKind
import com.quizzgame.core.error.operation.RetrySafety
import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.ui.common.presentation.errorUiModel
import com.quizzgame.core.error.ui.tv.policy.TvErrorDecisionPolicy
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.core.ui.media.GameTransition
import com.quizzgame.core.ui.media.GameTransitionStatus
import com.quizzgame.core.ui.tokens.QuizzPalette
import com.quizzgame.core.ui.tokens.QuizzTvLayout
import com.quizzgame.feature.room.tv.R
import com.quizzgame.feature.room.tv.presentation.TvLobbyIntent
import com.quizzgame.feature.room.tv.presentation.TvLobbyState
import com.quizzgame.feature.room.tv.ui.tags.TvLobbyTags
import com.quizzgame.shared.room.domain.entity.session.RoomStreamState
import com.quizzgame.shared.room.presentation.RoomTransitionStage
import com.quizzgame.shared.room.R as RoomR

@Composable
internal fun TvLobbyLaunch(
    state: TvLobbyState,
    stage: RoomTransitionStage,
    onBack: () -> Unit,
    onIntent: (TvLobbyIntent) -> Unit,
    closeFocus: FocusRequester,
    onClose: () -> Unit,
) {
    val failure = state.loadError()
    GameTransition(
        title = state.entry?.title,
        artwork = state.cover,
        mediaLoader = LocalTvMediaLoader.current,
        tint = state.cover?.presentation?.tint.themeColor(QuizzPalette.primary30),
        status = transitionStatus(state, stage, failure?.message),
        contentPadding = PaddingValues(
            horizontal = QuizzTvLayout.screenInset.dp,
            vertical = QuizzTvLayout.verticalInset.dp,
        ),
        modifier = Modifier.testTag(TvLobbyTags.ROOT),
        wide = true,
        actions = {
            if (!state.exiting) TransitionActions(state, failure?.retry, onBack, onIntent, closeFocus, onClose)
        },
        notice = {
            if (state.exitError != null) {
                state.notice()?.let { notice -> TvLobbyNotice(notice) { onIntent(TvLobbyIntent.RetryCommand) } }
            }
        },
    )
}

@Composable
private fun TransitionActions(
    state: TvLobbyState,
    retry: String?,
    onBack: () -> Unit,
    onIntent: (TvLobbyIntent) -> Unit,
    closeFocus: FocusRequester,
    onClose: () -> Unit,
) {
    val focus = remember(state.exitError != null) { FocusRequester() }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (state.exitError != null) {
            QuizzTvButton(
                { onIntent(TvLobbyIntent.DismissCommandError) },
                Modifier.focusRequester(focus),
                style = QuizzTvButtonStyle.SECONDARY,
            ) { Text(stringResource(R.string.room_stay)) }
        } else {
            QuizzTvButton(onBack, Modifier.focusRequester(focus), style = QuizzTvButtonStyle.SECONDARY) {
                Text(stringResource(RoomR.string.room_back))
            }
            if (retry != null) {
                QuizzTvButton({ onIntent(TvLobbyIntent.Retry) }) { Text(retry) }
            }
            if (state.snapshot?.permissions?.canClose == true) {
                QuizzTvButton(
                    onClose,
                    Modifier.focusRequester(closeFocus).testTag(TvLobbyTags.EXIT),
                    enabled = !state.sending,
                    style = QuizzTvButtonStyle.SECONDARY,
                ) { Text(stringResource(R.string.room_close_action)) }
            }
        }
    }
    TvEntryFocus(focus)
}

@Composable
private fun transitionStatus(
    state: TvLobbyState,
    stage: RoomTransitionStage,
    errorMessage: String?,
): GameTransitionStatus? {
    if (state.exiting) return GameTransitionStatus(stringResource(R.string.room_close_pending), inProgress = true)
    if (state.exitError != null) return null
    val detail = when (stage) {
        RoomTransitionStage.PREPARING -> stringResource(R.string.room_starting_description)
        RoomTransitionStage.STARTED -> stringResource(R.string.room_started_description)
        RoomTransitionStage.RECONNECTING -> stringResource(R.string.room_transition_reconnecting)
        RoomTransitionStage.UNAVAILABLE -> errorMessage ?: stringResource(RoomR.string.room_unavailable_description)
    }
    return GameTransitionStatus(stringResource(stage.label), detail, stage.inProgress)
}

private data class TvLobbyLoadError(val message: String?, val retry: String?)

@Composable
private fun TvLobbyState.loadError(): TvLobbyLoadError? {
    val failure = (stream as? RoomStreamState.Failed)?.failure ?: return null
    val context = ErrorOperationContext(OperationKind.INITIAL_LOAD, false, RetrySafety.SAFE_TO_REPEAT)
    val model = errorUiModel(TvErrorDecisionPolicy().decide(failure.cause, context))
    return TvLobbyLoadError(model.message, model.actions.firstOrNull { it.kind == ErrorActionKind.RETRY }?.label)
}
