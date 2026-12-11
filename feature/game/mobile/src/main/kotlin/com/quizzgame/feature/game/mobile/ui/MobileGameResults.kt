package com.quizzgame.feature.game.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzNoticeBanner
import com.quizzgame.core.ui.LocalQuizzGameColors
import com.quizzgame.core.ui.QuizzSceneIllustration
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.tokens.withTabularNumbers
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import com.quizzgame.shared.game.domain.entity.GameStanding
import com.quizzgame.shared.game.presentation.titleResource

@Composable
internal fun MobileGameResults(snapshot: GameSnapshot) {
    val result = snapshot.result
    val standings = remember(result, snapshot.leaderboard) {
        (result?.standings ?: snapshot.leaderboard.orEmpty()).sortedBy(GameStanding::rank)
    }
    if (result?.reason == "hostTimeout") {
        QuizzNoticeBanner(icon = QuizzStatusIcon.CLOCK) {
            Text(stringResource(R.string.game_host_timeout))
        }
    }
    if (snapshot.phase.terminal) {
        MobilePersonalResult(snapshot, standings.firstOrNull { it.playerId == snapshot.self?.playerId })
    }
    Text(
        stringResource(if (snapshot.phase.terminal) R.string.game_leaderboard else snapshot.phase.titleResource()),
        Modifier.semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
    )
    if (standings.isEmpty()) {
        Text(stringResource(R.string.game_no_standings), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    standings.forEach {
        key(it.playerId) { MobileStandingRow(it, it.playerId == snapshot.self?.playerId) }
    }
}

@Composable
private fun MobilePersonalResult(snapshot: GameSnapshot, ownStanding: GameStanding?) {
    val colors = LocalQuizzGameColors.current
    val score = snapshot.self?.score ?: ownStanding?.score
    val statistics = snapshot.result?.self
    Column(
        Modifier.fillMaxWidth()
            .background(colors.scoreHighlight, MaterialTheme.shapes.extraLarge)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        QuizzSceneIllustration(MaterialTheme.colorScheme.primary, colors.timerAccent, Modifier.size(112.dp)) {
            Icon(
                painterResource(QuizzStatusIcon.TOURNAMENT.resource),
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = colors.onScoreHighlight,
            )
        }
        if (score != null) {
            Text(
                stringResource(R.string.game_final_score),
                color = colors.onScoreHighlight,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                stringResource(R.string.game_points_value, score),
                color = colors.onScoreHighlight,
                style = MaterialTheme.typography.displaySmall.withTabularNumbers(),
            )
        }
        ownStanding?.let {
            Text(
                stringResource(R.string.game_rank, it.rank),
                Modifier.background(colors.streak, MaterialTheme.shapes.small)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                color = colors.onStreak,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (statistics != null) {
            Text(
                stringResource(R.string.game_correct_count, statistics.correctCount, statistics.answeredCount),
                textAlign = TextAlign.Center,
                color = colors.onScoreHighlight,
            )
            statistics.bestStreak?.let {
                Text(
                    stringResource(R.string.game_streak, it),
                    textAlign = TextAlign.Center,
                    color = colors.onScoreHighlight,
                )
            }
        }
    }
}

@Composable
private fun MobileStandingRow(standing: GameStanding, own: Boolean) {
    val colors = LocalQuizzGameColors.current
    val background = if (own) colors.scoreHighlight else MaterialTheme.colorScheme.surfaceContainer
    val foreground = if (own) colors.onScoreHighlight else MaterialTheme.colorScheme.onSurface
    Row(
        Modifier.fillMaxWidth().background(background, MaterialTheme.shapes.medium).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.background(colors.streak, MaterialTheme.shapes.small).padding(8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(standing.rank.toString(), color = colors.onStreak, style = MaterialTheme.typography.titleMedium)
        }
        Text(standing.name, Modifier.weight(1f), color = foreground, style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(R.string.game_points_value, standing.score),
            color = foreground,
            style = MaterialTheme.typography.titleMedium.withTabularNumbers(),
        )
    }
}
