package com.quizzgame.feature.gamemode.mobile.ui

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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.designsystem.mobile.media.QuizzMobileGameCard
import com.quizzgame.core.designsystem.mobile.media.QuizzMobileGameHeader
import com.quizzgame.core.designsystem.mobile.media.QuizzMobileMedia
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.media.quizzModeIcon
import com.quizzgame.core.ui.media.quizzModeTitle
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.tokens.QuizzCatalogDimensions
import com.quizzgame.feature.gamemode.mobile.R
import com.quizzgame.shared.catalog.domain.entity.GameMode
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.QuizEntry
import com.quizzgame.core.ui.R as UiR

@Composable
internal fun ModeQuizHeader(quiz: QuizEntry, modifier: Modifier = Modifier) {
    QuizzMobileGameHeader(
        quiz.cover,
        quiz.title,
        modifier,
        coverRatio = QuizzCatalogDimensions.compactHeroAspectRatio,
    ) {
        val available = quiz.modes.count { quiz.available && it.available }
        val modeCount = pluralStringResource(R.plurals.game_mode_count, available, available)
        Text(
            modeCount,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
internal fun ModeCard(
    mode: GameMode,
    available: Boolean,
    modifier: Modifier = Modifier,
    actionLabel: Int? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    if (onClick == null) {
        Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow) {
            ModeCopy(mode, available)
        }
    } else {
        QuizzMobileGameCard(onClick, modifier.fillMaxWidth()) {
            ModeCopy(mode, available, actionLabel)
        }
    }
}

@Composable
private fun ModeCopy(mode: GameMode, available: Boolean, actionLabel: Int? = null) {
    Row(
        Modifier.fillMaxWidth().padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ModeArtwork(mode)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                quizzModeTitle(mode.id.value, mode.title),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
            )
            mode.description?.takeIf { it.isNotBlank() }?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            ModeAccessLabel(mode.access, available)
            if (actionLabel != null) {
                Text(
                    stringResource(actionLabel),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else if (available && mode.access.status.allowsHost) {
                QuizzIconLabel(
                    QuizzStatusIcon.ROOM.resource,
                    iconSize = 14.dp,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                ) {
                    Text(
                        stringResource(R.string.game_mode_play_on_tv),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
        if (actionLabel != null) {
            Icon(
                painterResource(UiR.drawable.ic_quizz_back),
                null,
                Modifier.size(18.dp).rotate(180f),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun ModeArtwork(mode: GameMode) {
    val colors = MaterialTheme.colorScheme
    val shape = QuizzMobileLayout.thumbnailShape
    val highlight = mode.id == GameModeId.Turbo
    Box(
        Modifier.size(44.dp).clip(shape)
            .background(if (highlight) colors.tertiaryContainer else colors.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        val icon = mode.icon
        if (icon == null || icon is MediaSpec.Icon || icon == MediaSpec.Placeholder) {
            val symbol = quizzModeIcon(mode.id.value)
            Icon(
                painterResource(symbol.resource),
                null,
                Modifier.size(26.dp),
                tint = if (highlight) colors.onTertiaryContainer else colors.onSecondaryContainer,
            )
        } else {
            QuizzMobileMedia(icon, Modifier.matchParentSize())
        }
    }
}
