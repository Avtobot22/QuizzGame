package com.quizzgame.feature.gamemode.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.media.QuizzTvGameCard
import com.quizzgame.core.designsystem.tv.media.QuizzTvGameHeader
import com.quizzgame.core.designsystem.tv.media.QuizzTvMedia
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.core.ui.media.quizzModeIcon
import com.quizzgame.core.ui.media.quizzModeTitle
import com.quizzgame.feature.gamemode.tv.R
import com.quizzgame.shared.catalog.domain.entity.GameMode
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.QuizEntry
import com.quizzgame.core.ui.R as UiR

@Composable
internal fun ModeQuizHeader(quiz: QuizEntry, modifier: Modifier = Modifier) {
    QuizzTvGameHeader(
        quiz.cover,
        quiz.title,
        modifier,
        description = quiz.subtitle ?: quiz.description,
        coverRatio = 16f / 9f,
    ) {
        val modeCount = pluralStringResource(R.plurals.game_mode_count, quiz.modes.size, quiz.modes.size)
        val questionCount = quiz.questionCount?.let { pluralStringResource(R.plurals.game_mode_questions, it, it) }
        val facts = listOfNotNull(modeCount, questionCount)
        Text(
            facts.joinToString(" · "),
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
    val shape = MaterialTheme.shapes.large
    if (onClick == null) {
        Surface(
            modifier.fillMaxWidth(),
            shape = shape,
            colors = SurfaceDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f),
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) { ModeCopy(mode, available) }
    } else {
        QuizzTvGameCard(onClick, modifier.fillMaxWidth()) { ModeCopy(mode, available, actionLabel) }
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
            val hint = if (actionLabel != null) stringResource(actionLabel) else null
            if (hint != null) {
                Text(hint, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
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
    val shape = MaterialTheme.shapes.medium
    val highlight = mode.id == GameModeId.Turbo
    Box(
        Modifier.size(50.dp).clip(shape)
            .background(if (highlight) colors.tertiaryContainer else colors.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        val icon = mode.icon
        if (icon == null || icon is MediaSpec.Icon || icon == MediaSpec.Placeholder) {
            val symbol = quizzModeIcon(mode.id.value)
            Icon(
                painterResource(symbol.resource),
                null,
                Modifier.size(26.dp),
                tint = if (highlight) colors.onTertiaryContainer else colors.onPrimaryContainer,
            )
        } else {
            QuizzTvMedia(icon, Modifier.matchParentSize())
        }
    }
}
