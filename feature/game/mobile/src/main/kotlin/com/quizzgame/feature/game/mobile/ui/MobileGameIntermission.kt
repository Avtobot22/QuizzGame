package com.quizzgame.feature.game.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.quizzgame.core.ui.LocalQuizzGameColors
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.tokens.withTabularNumbers
import com.quizzgame.feature.game.mobile.ui.tags.MobileGameTags
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.presentation.GameUiState
import com.quizzgame.shared.game.presentation.remainingGameSeconds
import com.quizzgame.shared.game.presentation.timerDeadline
import com.quizzgame.shared.game.presentation.titleResource

@Composable
internal fun MobileGameIntermission(state: GameUiState) {
    val snapshot = state.snapshot ?: return
    val phase = snapshot.phase
    val waiting = phase == GamePhase.WAITING_FOR_HOST
    val hostPresent = snapshot.hostPresence?.present == true
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MobileIntermissionSymbol(if (waiting) QuizzStatusIcon.PAUSE else QuizzStatusIcon.TURBO)
            Text(
                stringResource(if (waiting) R.string.game_paused else phase.titleResource()),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            if (waiting) {
                val message = if (hostPresent) R.string.game_host_back else R.string.game_pause_player_hint
                Text(
                    stringResource(message),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            if (!waiting || !hostPresent) {
                MobileIntermissionTimer(state, waiting)
            }
        }
    }
}

@Composable
private fun MobileIntermissionSymbol(icon: QuizzStatusIcon) {
    val colors = LocalQuizzGameColors.current
    Box(
        Modifier.size(64.dp).background(colors.scoreHighlight, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(icon.resource),
            contentDescription = null,
            modifier = Modifier.size(34.dp),
            tint = colors.onScoreHighlight,
        )
    }
}

@Composable
private fun MobileIntermissionTimer(state: GameUiState, waiting: Boolean) {
    val time by rememberRemainingGameTime(state.game.anchor, state.snapshot?.timerDeadline)
    val seconds = time?.let(::remainingGameSeconds) ?: return
    Text(
        pluralStringResource(R.plurals.game_seconds, seconds, seconds),
        Modifier.testTag(MobileGameTags.TIMER),
        color = LocalQuizzGameColors.current.timerAccent,
        style = MaterialTheme.typography.displaySmall.withTabularNumbers(),
        textAlign = TextAlign.Center,
    )
    Text(
        stringResource(if (waiting) R.string.game_pause_timer else R.string.game_countdown_label),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelLarge,
        textAlign = TextAlign.Center,
    )
}
