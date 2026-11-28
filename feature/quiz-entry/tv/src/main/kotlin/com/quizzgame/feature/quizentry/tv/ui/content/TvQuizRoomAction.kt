package com.quizzgame.feature.quizentry.tv.ui.content

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvActionLabel
import com.quizzgame.core.designsystem.tv.QuizzTvButton
import com.quizzgame.core.designsystem.tv.QuizzTvConfirmationDialog
import com.quizzgame.core.designsystem.tv.QuizzTvNoticeBanner
import com.quizzgame.core.error.operation.ErrorOperationContext
import com.quizzgame.core.error.operation.OperationKind
import com.quizzgame.core.error.operation.RetrySafety
import com.quizzgame.core.error.ui.common.presentation.errorUiModel
import com.quizzgame.core.error.ui.tv.policy.TvErrorDecisionPolicy
import com.quizzgame.core.ui.status.QuizzNoticeTone
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.feature.quizentry.tv.R
import com.quizzgame.feature.quizentry.tv.presentation.TvQuizEntryIntent
import com.quizzgame.feature.quizentry.tv.presentation.TvQuizRoomState
import com.quizzgame.feature.quizentry.tv.ui.tags.TvQuizEntryTags
import com.quizzgame.shared.room.domain.entity.result.RoomFailure
import com.quizzgame.shared.room.domain.entity.result.RoomFailureReason
import com.quizzgame.core.ui.R as UiR

@Composable
internal fun TvQuizRoomAction(
    available: Boolean,
    state: TvQuizRoomState,
    onIntent: (TvQuizEntryIntent) -> Unit,
    onSignIn: (() -> Unit)?,
) {
    val canPlay = available || state.activeRoom != null
    val playFocus = remember { FocusRequester() }
    val signIn = onSignIn?.takeIf { state.activeRoom == null }
    var showSignIn by rememberSaveable(signIn != null) { mutableStateOf(false) }
    QuizzTvButton(
        onClick = {
            when {
                state.activeRoom != null -> onIntent(TvQuizEntryIntent.ResumeRoom)
                signIn != null -> showSignIn = true
                else -> onIntent(TvQuizEntryIntent.CreateRoom)
            }
        },
        modifier = Modifier.focusRequester(playFocus).testTag(TvQuizEntryTags.CREATE_ROOM),
        enabled = canPlay && !state.creating,
    ) { QuizzTvActionLabel(stringResource(UiR.string.quizz_action_play)) }

    if (showSignIn && canPlay && signIn != null) {
        QuizzTvConfirmationDialog(
            title = stringResource(UiR.string.quizz_sign_in_required),
            text = stringResource(R.string.quiz_entry_sign_in_description),
            onConfirm = {
                showSignIn = false
                signIn()
            },
            onDismissRequest = { showSignIn = false },
            modifier = Modifier.testTag(TvQuizEntryTags.SIGN_IN_PROMPT),
            confirmLabel = stringResource(UiR.string.quizz_action_sign_in),
            returnFocusRequester = playFocus,
            icon = QuizzStatusIcon.AUTH,
        )
    }

    TvQuizRoomFeedback(canPlay, signIn != null, state)
}

@Composable
private fun TvQuizRoomFeedback(canPlay: Boolean, requiresSignIn: Boolean, state: TvQuizRoomState) {
    if (!canPlay) {
        QuizzTvNoticeBanner(tone = QuizzNoticeTone.NEUTRAL, icon = QuizzStatusIcon.CATALOG) {
            Text(stringResource(R.string.quiz_entry_unavailable), style = MaterialTheme.typography.titleSmall)
        }
        return
    }
    val contextLabel = when {
        state.creating -> R.string.quiz_entry_creating_room
        requiresSignIn -> R.string.quiz_entry_room_auth_required
        else -> null
    }
    if (contextLabel != null) {
        QuizzTvNoticeBanner(icon = if (state.creating) QuizzStatusIcon.ROOM else QuizzStatusIcon.AUTH) {
            Text(stringResource(contextLabel), style = MaterialTheme.typography.bodyMedium)
        }
    }
    val failure = state.failure ?: return
    if (!requiresSignIn || failure.reason != RoomFailureReason.HOST_AUTH_REQUIRED) {
        TvRoomCreateError(failure)
    }
}

@Composable
private fun TvRoomCreateError(failure: RoomFailure) {
    val context = ErrorOperationContext(OperationKind.USER_COMMAND, true, RetrySafety.SAFE_TO_REPEAT)
    val error = errorUiModel(TvErrorDecisionPolicy().decide(failure.cause, context))
    QuizzTvNoticeBanner(tone = QuizzNoticeTone.ERROR, icon = error.icon) {
        Text(stringResource(R.string.quiz_entry_room_create_failed), style = MaterialTheme.typography.titleSmall)
        Text(
            error.title,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
