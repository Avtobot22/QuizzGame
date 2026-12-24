package com.quizzgame.feature.game.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.ui.LocalQuizzGameColors
import com.quizzgame.core.ui.QuizzProgressTrack
import com.quizzgame.core.ui.QuizzScore
import com.quizzgame.core.ui.quizzAwardMotion
import com.quizzgame.core.ui.quizzScoreLine
import com.quizzgame.core.ui.rememberScoreProgress
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.tokens.withTabularNumbers
import com.quizzgame.feature.game.tv.ui.tags.TvGameTags
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import com.quizzgame.shared.game.domain.entity.GameStanding
import com.quizzgame.shared.game.domain.entity.GameStatistics
import com.quizzgame.shared.game.domain.entity.InputTopology
import com.quizzgame.shared.game.presentation.titleResource

@Composable
internal fun TvGameResults(snapshot: GameSnapshot, modifier: Modifier) {
    val result = snapshot.result
    val lead = snapshot.leadingScore
    val progress = rememberScoreProgress(
        snapshot.phaseId,
        enabled = snapshot.hasAwards,
    )
    val isSolo = snapshot.rules.inputTopology == InputTopology.TV_REMOTE
    val standings = remember(result, snapshot.leaderboard) {
        (result?.standings ?: snapshot.leaderboard.orEmpty()).sortedBy(GameStanding::rank)
    }
    val showCelebration = snapshot.phase.terminal && result?.partial == false
    val podium = if (showCelebration && !isSolo) standings.take(3) else emptyList()
    val list = rememberLazyListState()
    val arrangement = if (showCelebration) {
        Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
    } else {
        Arrangement.spacedBy(10.dp)
    }
    LazyColumn(
        modifier,
        state = list,
        verticalArrangement = arrangement,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (result?.reason == "hostTimeout") item { Text(stringResource(R.string.game_host_timeout)) }
        when {
            isSolo -> item { TvPersonalScore(snapshot, showCelebration) }
            podium.isNotEmpty() -> item { TvGamePodium(podium) }
            !snapshot.phase.terminal -> item {
                Text(stringResource(snapshot.phase.titleResource()), style = MaterialTheme.typography.headlineMedium)
            }
        }
        if (!isSolo && standings.isEmpty()) {
            item {
                Text(stringResource(R.string.game_no_standings), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (!isSolo) {
            items(standings.drop(podium.size), key = GameStanding::playerId) {
                TvStandingRow(it, list.canScrollForward || list.canScrollBackward, progress, lead)
            }
        }
    }
}

@Composable
private fun TvPersonalScore(snapshot: GameSnapshot, showCelebration: Boolean) {
    val colors = LocalQuizzGameColors.current
    Column(
        Modifier.widthIn(max = 480.dp).fillMaxWidth()
            .background(colors.scoreHighlight, MaterialTheme.shapes.extraLarge)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (showCelebration) TvWinnerTrophy()
        snapshot.self?.let {
            Text(
                stringResource(R.string.game_final_score),
                color = colors.onScoreHighlight,
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                stringResource(R.string.game_points_value, it.score),
                color = colors.onScoreHighlight,
                style = MaterialTheme.typography.displayMedium.withTabularNumbers(),
            )
        }
        snapshot.result?.let { TvAnswerStatistics(it.self) }
    }
}

@Composable
private fun TvAnswerStatistics(statistics: GameStatistics?) {
    val colors = LocalQuizzGameColors.current
    Column(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            stringResource(R.string.game_correct_answers),
            Modifier.semantics { heading() },
            color = colors.onScoreHighlight,
            style = MaterialTheme.typography.titleMedium,
        )
        if (statistics == null) {
            Text(
                stringResource(R.string.game_statistics_unavailable),
                color = colors.onScoreHighlight,
            )
        } else {
            Text(
                pluralStringResource(
                    R.plurals.game_correct_count,
                    statistics.answeredCount,
                    statistics.correctCount,
                    statistics.answeredCount,
                ),
                Modifier.testTag(TvGameTags.CORRECT_ANSWERS),
                color = colors.onScoreHighlight,
                style = MaterialTheme.typography.headlineSmall.withTabularNumbers(),
            )
            if (statistics.answeredCount > 0) {
                QuizzProgressTrack(
                    statistics.correctCount.toFloat() / statistics.answeredCount,
                    SolidColor(colors.onScoreHighlight),
                    colors.onScoreHighlight.copy(alpha = 0.2f),
                    Modifier.fillMaxWidth(0.7f).padding(vertical = 6.dp),
                    height = 8.dp,
                )
            }
            statistics.bestStreak?.let {
                Text(stringResource(R.string.game_streak, it), color = colors.onScoreHighlight)
            }
        }
    }
}

@Composable
private fun TvGamePodium(standings: List<GameStanding>) {
    val ordered = if (standings.size == 3) listOf(standings[1], standings[0], standings[2]) else standings
    Row(
        Modifier.widthIn(max = if (standings.size == 1) 400.dp else PodiumWidth).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        ordered.forEach { standing ->
            TvPodiumPlace(standing, Modifier.weight(1f))
        }
    }
}

@Composable
private fun TvPodiumPlace(standing: GameStanding, modifier: Modifier) {
    val colors = LocalQuizzGameColors.current
    val winner = standing.rank == 1
    val background = if (winner) colors.streak else MaterialTheme.colorScheme.surfaceVariant
    val content = if (winner) colors.onStreak else MaterialTheme.colorScheme.onSurface
    val height = when (standing.rank) {
        1 -> 224.dp
        2 -> 158.dp
        else -> 132.dp
    }
    Column(
        modifier.heightIn(min = height)
            .background(background, MaterialTheme.shapes.large)
            .padding(horizontal = 12.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        if (winner) {
            TvWinnerTrophy()
            Text(
                stringResource(R.string.game_final_winner),
                color = content,
                style = MaterialTheme.typography.labelLarge,
            )
        } else {
            TvPodiumRank(standing.rank)
        }
        Text(
            standing.name,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            color = content,
            style = if (winner) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineSmall,
        )
        Text(
            stringResource(R.string.game_points_value, standing.score),
            textAlign = TextAlign.Center,
            color = content,
            style = MaterialTheme.typography.titleLarge.withTabularNumbers(),
        )
    }
}

@Composable
private fun TvWinnerTrophy() {
    val colors = LocalQuizzGameColors.current
    Box(
        Modifier.size(56.dp).background(colors.timerAccent, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(QuizzStatusIcon.TOURNAMENT.resource),
            contentDescription = null,
            modifier = Modifier.size(36.dp),
            tint = colors.onTimerAccent,
        )
    }
}

@Composable
private fun TvPodiumRank(rank: Int) {
    val colors = MaterialTheme.colorScheme
    val rankLabel = stringResource(R.string.game_rank, rank)
    Box(
        Modifier.size(34.dp).background(colors.surface, CircleShape)
            .clearAndSetSemantics { contentDescription = rankLabel },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            rank.toString(),
            color = colors.onSurface,
            style = MaterialTheme.typography.titleMedium.withTabularNumbers(),
        )
    }
}

@Composable
private fun TvStandingRow(standing: GameStanding, canFocus: Boolean, progress: State<Float>, lead: Long) {
    val game = LocalQuizzGameColors.current
    val first = standing.rank == 1
    var focused by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val ink = if (first) game.onStreak else colors.onSurface
    Row(
        Modifier.widthIn(max = PodiumWidth).fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .focusable(enabled = canFocus)
            .border(2.dp, if (focused) colors.onSurface else Color.Transparent, shape)
            .background(if (first) game.streak else colors.surfaceVariant, shape)
            .quizzScoreLine(standing.score, standing.pointsAwarded, lead, progress, ink.copy(alpha = 0.55f))
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TvPodiumRank(standing.rank)
        if (first) {
            Icon(painterResource(QuizzStatusIcon.TOURNAMENT.resource), null, Modifier.size(28.dp), tint = ink)
        }
        Text(standing.name, Modifier.weight(1f), color = ink, style = MaterialTheme.typography.titleLarge)
        standing.pointsAwarded?.takeIf { it > 0 }?.let {
            Text(
                stringResource(R.string.game_points, it),
                Modifier.quizzAwardMotion(progress).background(game.answerCorrect, CircleShape)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                color = game.onAnswerCorrect,
                style = MaterialTheme.typography.titleMedium.withTabularNumbers(),
            )
        }
        QuizzScore(
            standing.score,
            standing.pointsAwarded,
            progress,
            MaterialTheme.typography.headlineSmall.copy(color = ink),
            Modifier.testTag(TvGameTags.STANDING + standing.playerId),
        ) { stringResource(R.string.game_points_value, it) }
    }
}

private val PodiumWidth = 792.dp
