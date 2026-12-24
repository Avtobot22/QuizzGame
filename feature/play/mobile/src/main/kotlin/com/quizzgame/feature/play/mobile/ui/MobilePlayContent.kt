package com.quizzgame.feature.play.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzConfirmationDialog
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.designsystem.mobile.QuizzScreenScaffold
import com.quizzgame.core.designsystem.mobile.QuizzTopBar
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.feature.play.mobile.R
import com.quizzgame.feature.play.mobile.presentation.MobilePlayIntent
import com.quizzgame.feature.play.mobile.presentation.MobilePlayState
import com.quizzgame.feature.play.mobile.ui.tags.MobilePlayTags
import com.quizzgame.shared.room.domain.entity.result.RoomFailureReason
import com.quizzgame.core.ui.R as UiR

@Composable
internal fun MobilePlayContent(
    state: MobilePlayState,
    onIntent: (MobilePlayIntent) -> Unit,
    modifier: Modifier = Modifier,
    onScan: () -> Unit = {},
    onSignIn: () -> Unit = {},
    activeGame: @Composable (Modifier, @Composable () -> Unit) -> Unit = { _, empty -> empty() },
) {
    val needsSignIn = state.failure?.reason == RoomFailureReason.PARTICIPANT_AUTH_REQUIRED &&
        state.account == null && state.activeRoom == null
    var showSignIn by rememberSaveable(state.code, needsSignIn) { mutableStateOf(needsSignIn) }
    val play = {
        if (needsSignIn) showSignIn = true else onIntent(MobilePlayIntent.Connect)
    }
    QuizzScreenScaffold(modifier.testTag(MobilePlayTags.ROOT), topBar = {
        QuizzTopBar(stringResource(R.string.play_title), Modifier.testTag(MobilePlayTags.TOOLBAR))
    }) { padding ->
        MobilePlayLayout(state, onIntent, onScan, play, Modifier.fillMaxSize().padding(padding), activeGame)
    }
    if (needsSignIn && showSignIn) {
        QuizzConfirmationDialog(
            title = stringResource(UiR.string.quizz_sign_in_required),
            text = stringResource(R.string.play_sign_in_description),
            onConfirm = {
                showSignIn = false
                onSignIn()
            },
            onDismissRequest = { showSignIn = false },
            modifier = Modifier.testTag(MobilePlayTags.SIGN_IN_PROMPT),
            confirmLabel = stringResource(UiR.string.quizz_action_sign_in),
            icon = QuizzStatusIcon.AUTH,
        )
    }
}

@Composable
private fun MobilePlayLayout(
    state: MobilePlayState,
    onIntent: (MobilePlayIntent) -> Unit,
    onScan: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    activeGame: @Composable (Modifier, @Composable () -> Unit) -> Unit,
) {
    BoxWithConstraints(modifier) {
        val wide = maxWidth >= 720.dp
        val compact = maxHeight < 400.dp
        val hasRoom = state.activeRoom != null
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = QuizzMobileLayout.pageGutter)
                .padding(top = 12.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            activeGame(Modifier.widthIn(max = QuizzMobileLayout.contentWidth)) {
                if (wide) {
                    Row(
                        Modifier.widthIn(max = 1040.dp),
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        MobilePlayIntro(hasRoom, compact, Modifier.weight(1f))
                        MobilePlayConnection(state, onIntent, onScan, onPlay, Modifier.weight(1f))
                    }
                } else {
                    val contentWidth = Modifier.widthIn(max = 440.dp).fillMaxWidth()
                    MobilePlayIntro(hasRoom, compact, contentWidth)
                    MobilePlayConnection(state, onIntent, onScan, onPlay, contentWidth)
                }
            }
        }
    }
}
