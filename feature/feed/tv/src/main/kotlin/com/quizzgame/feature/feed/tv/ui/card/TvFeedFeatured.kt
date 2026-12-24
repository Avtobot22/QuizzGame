package com.quizzgame.feature.feed.tv.ui.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvButton
import com.quizzgame.core.designsystem.tv.media.QuizzTvBackdrop
import com.quizzgame.core.designsystem.tv.media.QuizzTvGameCardShape
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.media.hasCatalogArtwork
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.tokens.QuizzTvLayout
import com.quizzgame.feature.feed.tv.R
import com.quizzgame.feature.feed.tv.ui.tags.TvFeedTags
import com.quizzgame.shared.catalog.domain.entity.QuizCard

@Composable
internal fun TvFeedFeatured(card: QuizCard, onOpen: () -> Unit, topAction: (@Composable () -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val contentInset = QuizzTvLayout.featuredContentInset.dp
    Box(
        Modifier.fillMaxWidth().padding(horizontal = QuizzTvLayout.screenInset.dp)
            .heightIn(min = QuizzTvLayout.featuredHeight.dp).testTag(TvFeedTags.FEATURED)
            .clip(QuizzTvGameCardShape),
        contentAlignment = Alignment.CenterStart,
    ) {
        QuizzTvBackdrop(card.image, Modifier.matchParentSize(), fullBleed = true)
        Column(
            Modifier.fillMaxWidth(0.46f)
                .padding(start = contentInset, top = contentInset, bottom = contentInset),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuizzIconLabel(QuizzStatusIcon.TURBO.resource, iconSize = 18.dp, tint = colors.primary) {
                Text(stringResource(R.string.feed_featured), color = colors.primary, style = typography.labelLarge)
            }
            Text(
                card.title,
                Modifier.semantics { heading() },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = typography.headlineLarge,
            )
            card.subtitle?.takeIf { it.isNotBlank() }?.let {
                Text(
                    it,
                    color = colors.onSurfaceVariant,
                    style = typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            QuizzTvButton(onOpen, Modifier.padding(top = 4.dp)) {
                Text(stringResource(R.string.feed_featured_open))
            }
        }
        if (topAction != null) {
            Box(Modifier.align(Alignment.TopEnd).padding(top = 12.dp, end = contentInset)) {
                topAction()
            }
        }
    }
}

internal fun List<QuizCard>.featuredGame(): QuizCard? =
    firstOrNull { it.image.hasCatalogArtwork() } ?: firstOrNull()
