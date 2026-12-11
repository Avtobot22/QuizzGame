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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.ui.LocalQuizzGameColors
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.tokens.withTabularNumbers
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import com.quizzgame.shared.game.domain.entity.GameStanding
import com.quizzgame.shared.game.domain.entity.InputTopology
import com.quizzgame.shared.game.presentation.titleResource

@Composable
internal fun TvGameResults(snapshot: GameSnapshot, modifier: Modifier) {
    val result = snapshot.result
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
                TvStandingRow(it, list.canScrollForward || list.canScrollBackward)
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
        snapshot.result?.self?.let {
            Text(
                stringResource(R.string.game_correct_count, it.correctCount, it.answeredCount),
                color = colors.onScoreHighlight,
                style = MaterialTheme.typography.titleMedium,
            )
            it.bestStreak?.let { streak ->
                Text(stringResource(R.string.game_streak, streak), color = colors.onScoreHighlight)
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
private fun TvStandingRow(standing: GameStanding, canFocus: Boolean) {
    var focused by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    Row(
        Modifier.widthIn(max = PodiumWidth).fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .focusable(enabled = canFocus)
            .border(2.dp, if (focused) colors.onSurface else Color.Transparent, shape)
            .background(colors.surfaceVariant, shape)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.game_rank, standing.rank), style = MaterialTheme.typography.titleMedium)
        Text(standing.name, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        Text(
            stringResource(R.string.game_points_value, standing.score),
            style = MaterialTheme.typography.titleLarge.withTabularNumbers(),
        )
    }
}

private val PodiumWidth = 792.dp
