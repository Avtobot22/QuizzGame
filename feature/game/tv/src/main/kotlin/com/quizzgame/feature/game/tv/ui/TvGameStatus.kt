package com.quizzgame.feature.game.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvButton
import com.quizzgame.core.designsystem.tv.QuizzTvSkeleton
import com.quizzgame.core.ui.LocalQuizzGameColors
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.QuizzProgressTrack
import com.quizzgame.core.ui.quizzSkeleton
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.tokens.withTabularNumbers
import com.quizzgame.feature.game.tv.ui.tags.TvGameTags
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.AnswerSubmissionState
import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GameConnectionState
import com.quizzgame.shared.game.presentation.GameIntent
import com.quizzgame.shared.game.presentation.GameUiState
import com.quizzgame.shared.game.presentation.answerTimeFraction
import com.quizzgame.shared.game.presentation.remainingGameSeconds
import com.quizzgame.shared.game.presentation.timerDeadline

@Composable
internal fun TvGameTimer(state: GameUiState) {
    val snapshot = state.snapshot ?: return
    val time by rememberRemainingGameTime(state.game.anchor, snapshot.timerDeadline)
    val remaining = time ?: return
    val seconds = remainingGameSeconds(remaining)
    val gameColors = LocalQuizzGameColors.current
    Column(
        Modifier.widthIn(min = 132.dp).testTag(TvGameTags.TIMER)
            .background(gameColors.streak, MaterialTheme.shapes.medium)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            pluralStringResource(R.plurals.game_seconds, seconds, seconds),
            color = gameColors.onStreak,
            style = MaterialTheme.typography.titleLarge.withTabularNumbers(),
        )
        snapshot.answerTimeFraction(remaining)?.let {
            Box(Modifier.widthIn(max = 132.dp)) {
                QuizzProgressTrack(it, SolidColor(gameColors.timerAccent), gameColors.onStreak.copy(alpha = 0.19f))
            }
        }
    }
}

@Composable
internal fun TvGameLoading(modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        val colors = LocalQuizzGameColors.current
        Row(
            Modifier.fillMaxWidth().background(colors.scoreHighlight, MaterialTheme.shapes.large)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(QuizzStatusIcon.TURBO.resource),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = colors.onScoreHighlight,
            )
            Text(
                stringResource(R.string.game_warmup),
                color = colors.onScoreHighlight,
                style = MaterialTheme.typography.headlineSmall,
            )
        }
        QuizzTvSkeleton(stringResource(R.string.game_connecting), Modifier.weight(1f).fillMaxWidth()) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.fillMaxWidth().height(64.dp).quizzSkeleton(MaterialTheme.shapes.large))
                repeat(2) {
                    Row(
                        Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        repeat(2) {
                            Spacer(Modifier.weight(1f).fillMaxSize().quizzSkeleton(MaterialTheme.shapes.large))
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun TvGameActions(state: GameUiState, onIntent: (GameIntent) -> Unit) {
    val snapshot = state.snapshot ?: return
    val advanceDelay by rememberRemainingGameTime(state.game.anchor, snapshot.timing.advanceAvailableAt)
    val message = state.actionNoticeResource()
    val progress = snapshot.answerProgress?.takeIf { snapshot.reveal == null }
    if (message == null && !snapshot.permissions.canAdvance && progress == null) return
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        message?.let {
            Text(
                stringResource(it),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (state.game.submission is AnswerSubmissionState.Unknown && state.canAnswer) {
            val remaining by rememberRemainingGameTime(state.game.anchor, snapshot.timing.deadlineAt)
            if ((remaining ?: 0L) > 0L) {
                QuizzTvButton({ onIntent(GameIntent.RetryAnswer(snapshot.key)) }) {
                    Text(stringResource(R.string.game_retry))
                }
            }
        }
        progress?.let {
            val colors = MaterialTheme.colorScheme
            QuizzIconLabel(
                QuizzStatusIcon.PEOPLE.resource,
                Modifier.background(colors.primaryContainer, MaterialTheme.shapes.medium)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                tint = colors.onPrimaryContainer,
            ) {
                Text(
                    stringResource(R.string.game_answered, it.answered, it.eligible),
                    color = colors.onPrimaryContainer,
                    style = MaterialTheme.typography.titleMedium.withTabularNumbers(),
                )
            }
        }
        Spacer(Modifier.weight(1f))
        if (snapshot.permissions.canAdvance) {
            TvAdvanceButton(state, advanceDelay, onIntent)
        }
    }
}

@Composable
private fun TvAdvanceButton(state: GameUiState, delay: Long?, onIntent: (GameIntent) -> Unit) {
    val phase = state.snapshot?.key ?: return
    QuizzTvButton(
        { onIntent(GameIntent.Command(phase, GameCommand.ADVANCE)) },
        modifier = Modifier.testTag(TvGameTags.ADVANCE),
        enabled = state.hostReady && (delay ?: 0L) == 0L,
    ) { Text(stringResource(R.string.game_advance)) }
}

private fun GameUiState.actionNoticeResource(): Int? = when {
    exitFailure != null -> R.string.game_exit_unknown
    game.submission is AnswerSubmissionState.Unknown -> R.string.game_unknown
    game.failure != null && game.connection == GameConnectionState.LIVE -> R.string.game_error
    snapshot?.reveal != null -> null
    game.submission is AnswerSubmissionState.Accepted -> R.string.game_accepted
    game.submission is AnswerSubmissionState.Sending -> R.string.game_sending
    else -> null
}
