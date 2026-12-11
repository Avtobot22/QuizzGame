package com.quizzgame.feature.game.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvButton
import com.quizzgame.core.designsystem.tv.QuizzTvPanel
import com.quizzgame.core.designsystem.tv.QuizzTvStatusContent
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.core.ui.LocalQuizzGameColors
import com.quizzgame.core.ui.status.QuizzNoticeTone
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.presentation.GameIntent
import com.quizzgame.shared.game.presentation.GameUiState
import com.quizzgame.shared.game.presentation.titleResource

@Composable
internal fun TvGameIntermission(state: GameUiState, modifier: Modifier, mediaReady: Boolean) {
    Box(modifier, contentAlignment = Alignment.Center) {
        QuizzTvStatusContent(icon = QuizzStatusIcon.TURBO, tone = QuizzNoticeTone.INFORMATION) {
            TvGameSceneTitle(requireNotNull(state.snapshot).phase.titleResource())
            TvGameTimer(state)
            if (!mediaReady) Text(stringResource(R.string.game_media_failed), color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
internal fun TvGamePause(
    state: GameUiState,
    onIntent: (GameIntent) -> Unit,
    back: FocusRequester,
    resume: FocusRequester,
    modifier: Modifier,
) {
    val canResume = state.snapshot?.permissions?.canResume == true
    val hostPresent = state.snapshot?.hostPresence?.present == true
    val enabled = state.canResumeFromPause
    Box(modifier, contentAlignment = Alignment.Center) {
        QuizzTvPanel(
            contentPadding = PaddingValues(28.dp),
            itemSpacing = 0.dp,
            modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TvGamePauseSymbol()
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(if (canResume) R.string.game_resume_title else R.string.game_paused),
                        Modifier.semantics { heading() },
                        style = MaterialTheme.typography.displaySmall,
                    )
                    if (canResume) {
                        QuizzTvButton(
                            { onIntent(GameIntent.Command(GameCommand.RESUME)) },
                            modifier = Modifier.focusRequester(resume).focusProperties { up = back },
                            enabled = enabled,
                        ) { Text(stringResource(R.string.game_resume)) }
                    } else {
                        TvGamePauseWaiting(state, hostPresent)
                    }
                }
            }
        }
    }
    TvEntryFocus(resume, requested = enabled)
}

@Composable
private fun TvGamePauseWaiting(state: GameUiState, hostPresent: Boolean) {
    val message = if (hostPresent) R.string.game_host_back else R.string.game_pause_player_hint
    Text(
        stringResource(message),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.titleMedium,
    )
    if (!hostPresent) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            TvGameTimer(state)
            Text(stringResource(R.string.game_pause_timer), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

internal val GameUiState.canResumeFromPause: Boolean
    get() = snapshot?.phase == GamePhase.WAITING_FOR_HOST && snapshot?.permissions?.canResume == true &&
        game.interactive && game.presenceReady && !game.commandPending

@Composable
private fun TvGamePauseSymbol() {
    val colors = LocalQuizzGameColors.current
    Box(
        Modifier.size(104.dp).background(colors.scoreHighlight, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(QuizzStatusIcon.PAUSE.resource),
            contentDescription = null,
            modifier = Modifier.size(54.dp),
            tint = colors.onScoreHighlight,
        )
    }
}

@Composable
private fun TvGameSceneTitle(title: Int) {
    Text(
        stringResource(title),
        Modifier.semantics { heading() },
        style = MaterialTheme.typography.displaySmall,
        textAlign = TextAlign.Center,
    )
}
