package com.quizzgame.feature.game.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileProgressTrack
import com.quizzgame.core.designsystem.mobile.QuizzNoticeBanner
import com.quizzgame.core.ui.LocalQuizzGameColors
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.QuizzSceneIllustration
import com.quizzgame.core.ui.QuizzScore
import com.quizzgame.core.ui.quizzAwardMotion
import com.quizzgame.core.ui.quizzScoreLine
import com.quizzgame.core.ui.rememberScoreProgress
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.tokens.withTabularNumbers
import com.quizzgame.feature.game.mobile.ui.tags.MobileGameTags
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import com.quizzgame.shared.game.domain.entity.GameStanding
import com.quizzgame.shared.game.domain.entity.GameStatistics
import com.quizzgame.shared.game.presentation.titleResource

@Composable
internal fun MobileGameResults(snapshot: GameSnapshot) {
    val result = snapshot.result
    val lead = snapshot.leadingScore
    val progress = rememberScoreProgress(
        snapshot.phaseId,
        enabled = snapshot.hasAwards,
    )
    val standings = remember(result, snapshot.leaderboard) {
        (result?.standings ?: snapshot.leaderboard.orEmpty()).sortedBy(GameStanding::rank)
    }
    if (result?.reason == "hostTimeout") {
        QuizzNoticeBanner(icon = QuizzStatusIcon.CLOCK) {
            Text(stringResource(R.string.game_host_timeout))
        }
    }
    val own = standings.firstOrNull { it.playerId == snapshot.self?.playerId }
    if (snapshot.phase.terminal) {
        MobilePersonalResult(snapshot, own)
    } else if (own != null) {
        val colors = LocalQuizzGameColors.current
        Text(
            stringResource(R.string.game_your_rank, own.rank),
            Modifier.fillMaxWidth().testTag(MobileGameTags.OWN_RANK)
                .background(colors.scoreHighlight, MaterialTheme.shapes.large).padding(16.dp),
            color = colors.onScoreHighlight,
            style = MaterialTheme.typography.headlineSmall,
        )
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
        key(it.playerId) { MobileStandingRow(it, it.playerId == snapshot.self?.playerId, progress, lead) }
    }
}

@Composable
private fun MobilePersonalResult(snapshot: GameSnapshot, ownStanding: GameStanding?) {
    val colors = LocalQuizzGameColors.current
    val score = snapshot.self?.score ?: ownStanding?.score
    Column(
        Modifier.fillMaxWidth()
            .background(colors.scoreHighlight, MaterialTheme.shapes.extraLarge)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        val icon = if (snapshot.result?.partial == false) QuizzStatusIcon.TOURNAMENT else QuizzStatusIcon.PAUSE
        QuizzSceneIllustration(MaterialTheme.colorScheme.primary, colors.timerAccent, Modifier.size(96.dp)) {
            Icon(
                painterResource(icon.resource),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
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
    }
    MobileAnswerStatistics(snapshot.result?.self)
}

@Composable
private fun MobileAnswerStatistics(statistics: GameStatistics?) {
    Column(
        Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.shapes.large)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            stringResource(R.string.game_correct_answers),
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
        )
        if (statistics == null) {
            Text(
                stringResource(R.string.game_statistics_unavailable),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                pluralStringResource(
                    R.plurals.game_correct_count,
                    statistics.answeredCount,
                    statistics.correctCount,
                    statistics.answeredCount,
                ),
                Modifier.testTag(MobileGameTags.CORRECT_ANSWERS),
                style = MaterialTheme.typography.headlineSmall.withTabularNumbers(),
            )
            if (statistics.answeredCount > 0) {
                QuizzMobileProgressTrack(
                    statistics.correctCount.toFloat() / statistics.answeredCount,
                    Modifier.padding(vertical = 6.dp),
                    height = 8.dp,
                )
            }
            statistics.bestStreak?.let {
                QuizzIconLabel(QuizzStatusIcon.TURBO.resource, tint = MaterialTheme.colorScheme.primary) {
                    Text(stringResource(R.string.game_streak, it), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun MobileStandingRow(standing: GameStanding, own: Boolean, progress: State<Float>, lead: Long) {
    val colors = LocalQuizzGameColors.current
    val background = if (own) colors.scoreHighlight else MaterialTheme.colorScheme.surfaceContainer
    val foreground = if (own) colors.onScoreHighlight else MaterialTheme.colorScheme.onSurface
    Row(
        Modifier.fillMaxWidth().background(background, MaterialTheme.shapes.medium)
            .quizzScoreLine(standing.score, standing.pointsAwarded, lead, progress, foreground.copy(alpha = 0.5f))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val first = standing.rank == 1
        val rankBackground = if (first) colors.streak else MaterialTheme.colorScheme.surfaceContainerHighest
        val rankColor = if (first) colors.onStreak else MaterialTheme.colorScheme.onSurface
        val rankLabel = stringResource(R.string.game_rank, standing.rank)
        Box(
            Modifier.sizeIn(minWidth = 36.dp, minHeight = 36.dp)
                .background(rankBackground, CircleShape)
                .clearAndSetSemantics { contentDescription = rankLabel },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                standing.rank.toString(),
                color = rankColor,
                style = MaterialTheme.typography.titleMedium.withTabularNumbers(),
            )
        }
        val name = if (own) stringResource(R.string.game_own_name, standing.name) else standing.name
        Text(
            name,
            Modifier.weight(1f),
            color = foreground,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Column(horizontalAlignment = Alignment.End) {
            QuizzScore(
                standing.score,
                standing.pointsAwarded,
                progress,
                MaterialTheme.typography.titleMedium.copy(color = foreground),
                Modifier.testTag(MobileGameTags.STANDING + standing.playerId),
            ) { stringResource(R.string.game_points_value, it) }
            standing.pointsAwarded?.takeIf { it > 0 }?.let {
                Text(
                    stringResource(R.string.game_points, it),
                    Modifier.quizzAwardMotion(progress).background(colors.answerCorrect, CircleShape)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    color = colors.onAnswerCorrect,
                    style = MaterialTheme.typography.labelLarge.withTabularNumbers(),
                )
            }
        }
    }
}
