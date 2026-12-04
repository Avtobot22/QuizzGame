package com.quizzgame.feature.quizentry.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileFavoriteMark
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.designsystem.mobile.media.QuizzMobileBadge
import com.quizzgame.core.designsystem.mobile.media.QuizzMobileHero
import com.quizzgame.core.designsystem.mobile.media.readableColor
import com.quizzgame.feature.quizentry.mobile.R
import com.quizzgame.feature.quizentry.mobile.ui.tags.MobileQuizEntryTags
import com.quizzgame.shared.catalog.domain.entity.QuizEntry
import com.quizzgame.shared.commerce.presentation.badgeResource

@Composable
internal fun MobileQuizEntryContent(
    entry: QuizEntry,
    onConnect: () -> Unit,
    modifier: Modifier = Modifier,
    onModes: (() -> Unit)? = null,
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = QuizzMobileLayout.contentWidth).fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            MobileQuizEntryCover(entry)
            Column(
                Modifier.fillMaxWidth().padding(
                    start = QuizzMobileLayout.pageGutter,
                    end = QuizzMobileLayout.pageGutter,
                    bottom = QuizzMobileLayout.pageGutter,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MobileQuizEntryLabels(entry)
                    Text(
                        entry.title,
                        Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineMedium,
                        color = entry.accentColor.readableColor(
                            MaterialTheme.colorScheme.onSurface,
                            MaterialTheme.colorScheme.background,
                        ),
                    )
                    MobileQuizEntryMetadata(entry)
                }
                val subtitle = entry.subtitle?.takeIf { it.isNotBlank() }
                val description = entry.description?.takeIf { it.isNotBlank() && it != subtitle }
                if (subtitle != null || description != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        subtitle?.let { Text(it, style = MaterialTheme.typography.titleMedium) }
                        description?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                MobileQuizEntryStatus(entry.user)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (onModes != null) MobileEntryModeAction(entry, onModes)
                    MobileQuizEntryConnection(entry.available, onConnect, secondary = onModes != null)
                }
            }
        }
    }
}

@Composable
private fun MobileQuizEntryLabels(entry: QuizEntry) {
    val commerceBadge = entry.commerce.badgeResource()
    if (entry.badge == null && commerceBadge == null) return
    FlowRow(
        Modifier.padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        commerceBadge?.let { QuizzMobileBadge(stringResource(it)) }
        entry.badge?.let {
            QuizzMobileBadge(
                it.text,
                Modifier.align(Alignment.CenterVertically),
                foreground = it.foreground,
                background = it.background,
                live = it.live,
            )
        }
    }
}

@Composable
private fun MobileQuizEntryCover(entry: QuizEntry) {
    QuizzMobileHero(entry.cover) {
        if (entry.user.bookmarked) {
            QuizzMobileFavoriteMark(
                stringResource(R.string.entry_bookmarked),
                Modifier.align(Alignment.TopEnd).padding(12.dp).testTag(MobileQuizEntryTags.FAVORITE),
            )
        }
    }
}
