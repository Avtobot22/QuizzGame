package com.quizzgame.feature.room.mobile.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.quizzgame.core.designsystem.mobile.QuizzConfirmationDialog
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.designsystem.mobile.QuizzScreenScaffold
import com.quizzgame.core.designsystem.mobile.QuizzTopBar
import com.quizzgame.feature.room.mobile.R
import com.quizzgame.feature.room.mobile.presentation.MobileLobbyIntent
import com.quizzgame.feature.room.mobile.presentation.MobileLobbyState
import com.quizzgame.feature.room.mobile.ui.tags.MobileLobbyTags
import com.quizzgame.shared.room.presentation.RoomTransitionStage
import com.quizzgame.shared.room.presentation.transitionStage
import com.quizzgame.shared.room.R as RoomR

@Composable
internal fun MobileLobbyContent(
    state: MobileLobbyState,
    onBack: () -> Unit,
    onIntent: (MobileLobbyIntent) -> Unit,
) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    val inRoom = state.self != null && state.endReason == null
    val back = {
        when {
            state.exiting -> Unit
            inRoom -> confirm = true
            else -> onBack()
        }
    }
    val stage = state.stream.transitionStage()
    val showTransition = state.exiting || state.endReason == null && stage != null
    BackHandler { back() }
    if (showTransition) {
        MobileLobbyLaunch(state, stage ?: RoomTransitionStage.PREPARING, back, onIntent)
    } else {
        MobileLobbyScaffold(state, back, onIntent)
    }
    if (confirm && inRoom) {
        QuizzConfirmationDialog(
            stringResource(R.string.room_leave_title),
            stringResource(R.string.room_leave_description),
            {
                confirm = false
                onIntent(MobileLobbyIntent.Leave)
            },
            { confirm = false },
            enabled = !state.sending,
            confirmLabel = stringResource(R.string.room_leave),
        )
    }
}

@Composable
private fun MobileLobbyScaffold(state: MobileLobbyState, onBack: () -> Unit, onIntent: (MobileLobbyIntent) -> Unit) {
    val showLobby = state.endReason == null
    QuizzScreenScaffold(
        Modifier.testTag(MobileLobbyTags.ROOT),
        topBar = { if (showLobby) QuizzTopBar(stringResource(RoomR.string.room_lobby), onBack = onBack) },
    ) { inset ->
        Box(Modifier.fillMaxSize().padding(inset), contentAlignment = Alignment.TopCenter) {
            val modifier = Modifier.widthIn(max = QuizzMobileLayout.contentWidth).fillMaxSize()
                .padding(horizontal = QuizzMobileLayout.pageGutter)
            when {
                !showLobby -> MobileLobbyStatus(state, onBack)
                state.snapshot != null -> MobileLobbyReadyContent(
                    state,
                    onIntent,
                    onRetry = { onIntent(MobileLobbyIntent.RetryCommand) },
                    onLeave = onBack,
                    modifier = modifier,
                )
                else -> MobileLobbySkeleton(modifier)
            }
        }
    }
}
