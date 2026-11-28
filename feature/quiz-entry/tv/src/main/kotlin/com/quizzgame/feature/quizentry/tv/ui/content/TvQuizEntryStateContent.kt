package com.quizzgame.feature.quizentry.tv.ui.content

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.quizzgame.feature.quizentry.tv.presentation.TvQuizEntryIntent
import com.quizzgame.feature.quizentry.tv.presentation.TvQuizEntryState
import com.quizzgame.feature.quizentry.tv.ui.status.TvQuizEntryError
import com.quizzgame.feature.quizentry.tv.ui.status.TvQuizEntryLoading
import com.quizzgame.shared.room.domain.entity.result.RoomFailureReason

@Composable
internal fun TvQuizEntryStateContent(
    state: TvQuizEntryState,
    onIntent: (TvQuizEntryIntent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier,
    onSignIn: (playAfterSignIn: Boolean) -> Unit,
    authenticated: Boolean = false,
) {
    Box(modifier.fillMaxSize()) {
        when (state) {
            TvQuizEntryState.Loading -> TvQuizEntryLoading(onBack)
            is TvQuizEntryState.Error -> TvQuizEntryError(
                state.spec,
                { onIntent(TvQuizEntryIntent.Retry) },
                onSignIn = { onSignIn(false) },
                onBack = onBack,
            )
            is TvQuizEntryState.Content -> TvQuizEntryContent(
                state.value,
                onBack,
                Modifier.fillMaxSize(),
                room = state.room,
                onIntent = onIntent,
                onSignIn = { onSignIn(true) }.takeIf {
                    !authenticated && (
                        state.value.requiresAuthentication ||
                            state.room.failure?.reason == RoomFailureReason.HOST_AUTH_REQUIRED
                        )
                },
            )
        }
    }
}
