package com.quizzgame.feature.room.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileFact
import com.quizzgame.core.designsystem.mobile.quizzMobileHighlight
import com.quizzgame.feature.room.mobile.R
import com.quizzgame.feature.room.mobile.presentation.MobileLobbyGameInfo
import com.quizzgame.shared.room.domain.entity.snapshot.RoomPhase
import com.quizzgame.core.ui.R as UiR
import com.quizzgame.shared.room.R as RoomR

internal val MobileLobbyHeroHeight = 152.dp
private const val SECONDS_PER_MINUTE = 60

@Composable
internal fun MobileLobbyHero(title: String, phase: RoomPhase, gameInfo: MobileLobbyGameInfo?) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth()
            .quizzMobileHighlight()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                title,
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            gameInfo?.description?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (gameInfo != null) MobileLobbyGameMetadata(gameInfo)
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.65f))
        MobileLobbyGameStatus(phase)
    }
}

@Composable
private fun MobileLobbyGameMetadata(info: MobileLobbyGameInfo) {
    if (info.questionCount == null && info.durationSeconds == null) return
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        info.questionCount?.let { count ->
            QuizzMobileFact(
                UiR.drawable.ic_quizz_quiz,
                pluralStringResource(R.plurals.room_game_questions, count, count),
            )
        }
        info.durationSeconds?.let { seconds ->
            val minutes = (seconds - 1) / SECONDS_PER_MINUTE + 1
            QuizzMobileFact(
                UiR.drawable.ic_quizz_clock,
                pluralStringResource(R.plurals.room_game_minutes, minutes, minutes),
            )
        }
    }
}

@Composable
private fun MobileLobbyGameStatus(phase: RoomPhase) {
    val colors = MaterialTheme.colorScheme
    val label = if (phase == RoomPhase.STARTING) RoomR.string.room_starting else R.string.room_wait_host
    Row(
        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).background(colors.primary, CircleShape))
        Text(stringResource(label), style = MaterialTheme.typography.labelLarge, color = colors.onSurface)
    }
}
