package com.quizzgame.feature.feed.tv.ui.card

import android.animation.ValueAnimator
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.media.QuizzTvGameCard
import com.quizzgame.core.designsystem.tv.media.QuizzTvMedia
import com.quizzgame.core.designsystem.tv.media.quizzTvCoverHeight
import com.quizzgame.core.ui.QuizzFavoriteMark
import com.quizzgame.core.ui.media.QuizzCoverColors
import com.quizzgame.core.ui.media.QuizzCoverLayout
import com.quizzgame.core.ui.tokens.QuizzCatalogDimensions
import com.quizzgame.core.ui.tokens.QuizzTvLayout
import com.quizzgame.feature.feed.tv.R
import com.quizzgame.feature.feed.tv.ui.tags.TvFeedTags
import com.quizzgame.shared.catalog.domain.entity.QuizCard

@Composable
internal fun TvQuizCard(card: QuizCard, onClick: () -> Unit, modifier: Modifier = Modifier, parallax: Boolean = false) {
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    QuizzTvGameCard(
        onClick,
        modifier.width(QuizzTvLayout.cardWidth.dp).graphicsLayer {
            rotationY = if (parallax && focused && ValueAnimator.areAnimatorsEnabled()) -2f else 0f
        },
        interactionSource = interactions,
    ) {
        val badgeSpace = with(LocalDensity.current) {
            MaterialTheme.typography.labelMedium.lineHeight.toDp() * 2 + 16.dp
        }
        QuizzCoverLayout(
            aspectRatio = QuizzCatalogDimensions.artworkAspectRatio,
            inset = 12.dp,
            artwork = { QuizzTvMedia(card.image, it.testTag(TvFeedTags.artwork(card.id)), cropToFill = true) },
            modifier = Modifier.heightIn(min = quizzTvCoverHeight()),
            topClearance = badgeSpace,
            indicators = {
                Row(
                    Modifier.align(Alignment.TopStart).fillMaxWidth().padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TvQuizBadgeOverlay(card, Modifier.weight(1f))
                    TvQuizProgress(card)
                    if (card.user.bookmarked) {
                        val colors = MaterialTheme.colorScheme
                        QuizzFavoriteMark(
                            colors.tertiaryContainer,
                            colors.onTertiaryContainer,
                            stringResource(R.string.feed_quiz_bookmarked),
                        )
                    }
                }
            },
        ) {
            TvQuizCardCopy(card)
        }
    }
}

@Composable
private fun TvQuizCardCopy(card: QuizCard) {
    val typography = MaterialTheme.typography
    Text(
        card.title,
        color = QuizzCoverColors.title,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        style = typography.titleMedium,
    )
    card.subtitle?.takeIf { it.isNotBlank() }?.let {
        Text(
            it,
            color = QuizzCoverColors.subtitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = typography.bodyMedium,
        )
    }
}
