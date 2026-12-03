package com.quizzgame.feature.quizentry.tv.ui.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.media.QuizzTvBadge
import com.quizzgame.core.designsystem.tv.media.QuizzTvBadgeStyle
import com.quizzgame.core.designsystem.tv.media.readableColor
import com.quizzgame.core.ui.QuizzFavoriteMark
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.feature.quizentry.tv.R
import com.quizzgame.feature.quizentry.tv.ui.tags.TvQuizEntryTags
import com.quizzgame.shared.catalog.domain.entity.QuizEntry
import com.quizzgame.shared.commerce.presentation.badgeResource
import com.quizzgame.core.ui.R as UiR

@Composable
internal fun TvQuizEntryDetails(entry: QuizEntry) {
    val colors = MaterialTheme.colorScheme
    TvQuizEntryLabels(entry)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            entry.title,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
            color = entry.accentColor.readableColor(colors.onSurface, colors.background),
        )
        entry.subtitle?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
        }
    }
    entry.description?.takeIf { it.isNotBlank() && it != entry.subtitle }?.let {
        Text(it, style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
    }
    if (entry.questionCount != null || entry.durationSeconds != null) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            entry.questionCount?.let {
                val value = pluralStringResource(R.plurals.quiz_entry_question_count, it, it)
                EntryMetadata(UiR.drawable.ic_quizz_quiz, value)
            }
            entry.durationSeconds?.let {
                EntryMetadata(UiR.drawable.ic_quizz_clock, stringResource(R.string.quiz_entry_duration, (it + 59) / 60))
            }
        }
    }
    TvQuizEntryStatus(entry.user)
}

@Composable
private fun TvQuizEntryLabels(entry: QuizEntry) {
    val colors = MaterialTheme.colorScheme
    val commerceBadge = entry.commerce.badgeResource()
    if (commerceBadge == null && entry.badge == null && !entry.user.bookmarked) return
    FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        commerceBadge?.let { QuizzTvBadge(stringResource(it), live = false) }
        entry.badge?.let {
            QuizzTvBadge(
                it.text,
                it.live,
                Modifier.align(Alignment.CenterVertically),
                foreground = it.foreground,
                background = it.background,
                style = QuizzTvBadgeStyle.EMPHASIZED,
            )
        }
        if (entry.user.bookmarked) {
            Row(
                Modifier.align(Alignment.CenterVertically).testTag(TvQuizEntryTags.FAVORITE),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QuizzFavoriteMark(colors.tertiaryContainer, colors.onTertiaryContainer, contentDescription = null)
                Text(
                    stringResource(R.string.quiz_entry_bookmarked),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun EntryMetadata(icon: Int, text: String) {
    QuizzIconLabel(icon, iconSize = 16.dp, gap = 6.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant) {
        Text(text, style = MaterialTheme.typography.labelMedium)
    }
}
