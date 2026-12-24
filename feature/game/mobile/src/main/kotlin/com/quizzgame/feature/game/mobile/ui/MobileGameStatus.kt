package com.quizzgame.feature.game.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzButton
import com.quizzgame.core.designsystem.mobile.QuizzMobileSkeleton
import com.quizzgame.core.designsystem.mobile.QuizzNoticeBanner
import com.quizzgame.core.designsystem.mobile.QuizzSkeletonLine
import com.quizzgame.core.ui.LocalQuizzGameColors
import com.quizzgame.core.ui.QuizzProgressTrack
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.tokens.withTabularNumbers
import com.quizzgame.feature.game.mobile.ui.tags.MobileGameTags
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.AnswerInteraction
import com.quizzgame.shared.game.domain.entity.AnswerSubmissionState
import com.quizzgame.shared.game.domain.entity.GameConnectionState
import com.quizzgame.shared.game.presentation.GameIntent
import com.quizzgame.shared.game.presentation.GameUiState
import com.quizzgame.shared.game.presentation.answerTimeFraction
import com.quizzgame.shared.game.presentation.remainingGameSeconds
import com.quizzgame.shared.game.presentation.timerDeadline

@Composable
internal fun MobileGameTimer(state: GameUiState, label: String? = null) {
    val snapshot = state.snapshot ?: return
    val time by rememberRemainingGameTime(state.game.anchor, snapshot.timerDeadline)
    val gameColors = LocalQuizzGameColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (label != null) {
                Text(
                    label,
                    Modifier.align(Alignment.CenterVertically),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            time?.let {
                val seconds = remainingGameSeconds(it)
                Text(
                    pluralStringResource(R.plurals.game_seconds, seconds, seconds),
                    Modifier.testTag(MobileGameTags.TIMER)
                        .background(gameColors.streak, MaterialTheme.shapes.small)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    color = gameColors.onStreak,
                    style = MaterialTheme.typography.titleMedium.withTabularNumbers(),
                )
            }
        }
        time?.let(snapshot::answerTimeFraction)?.let {
            QuizzProgressTrack(
                it,
                SolidColor(gameColors.timerAccent),
                MaterialTheme.colorScheme.surfaceContainerHighest,
            )
        }
    }
}

@Composable
internal fun MobileGameStatus(state: GameUiState) {
    val notice = when {
        state.exitFailure != null -> R.string.game_exit_unknown
        state.game.failure != null && state.game.connection == GameConnectionState.LIVE &&
            state.game.submission == AnswerSubmissionState.Idle -> R.string.game_error
        else -> null
    }
    if (notice != null) {
        QuizzNoticeBanner(icon = QuizzStatusIcon.GENERIC) {
            Text(stringResource(notice))
        }
    }
}

@Composable
internal fun MobileAnswerActions(state: GameUiState, withinTime: Boolean, onIntent: (GameIntent) -> Unit) {
    val phase = state.snapshot?.key ?: return
    MobileSubmissionNotice(state, withinTime)
    if (state.game.submission is AnswerSubmissionState.Unknown && state.canAnswer && withinTime) {
        QuizzButton({ onIntent(GameIntent.RetryAnswer(phase)) }, Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.game_retry))
        }
    }
    val multi = state.question?.interaction as? AnswerInteraction.MultiChoice
    if (multi != null && state.editable && withinTime) {
        QuizzButton({ onIntent(GameIntent.Submit(phase)) }, Modifier.fillMaxWidth(), enabled = state.canSubmit) {
            Text(stringResource(R.string.game_submit))
        }
    }
}

@Composable
private fun MobileSubmissionNotice(state: GameUiState, withinTime: Boolean) {
    val notice = when (state.game.submission) {
        is AnswerSubmissionState.Sending -> R.string.game_sending to QuizzStatusIcon.SYNC
        is AnswerSubmissionState.Accepted -> R.string.game_accepted to QuizzStatusIcon.CHECK
        is AnswerSubmissionState.Unknown -> R.string.game_unknown to QuizzStatusIcon.NETWORK
        AnswerSubmissionState.Idle -> if (withinTime || !state.game.interactive) {
            null
        } else {
            R.string.game_missed to QuizzStatusIcon.CLOCK
        }
    }
    if (notice != null) {
        QuizzNoticeBanner(icon = notice.second, compact = true) {
            Text(
                stringResource(notice.first),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
internal fun MobileGameLoading() {
    QuizzNoticeBanner(icon = QuizzStatusIcon.TURBO) {
        Text(stringResource(R.string.game_warmup), style = MaterialTheme.typography.titleMedium)
    }
    QuizzMobileSkeleton(stringResource(R.string.game_connecting)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            QuizzSkeletonLine(Modifier.fillMaxWidth().height(80.dp))
            repeat(4) { QuizzSkeletonLine(Modifier.fillMaxWidth().height(60.dp)) }
        }
    }
}
