package com.quizzgame.feature.feed.mobile.ui.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileFavoriteMark
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.designsystem.mobile.media.QuizzMobileBadge
import com.quizzgame.core.designsystem.mobile.media.QuizzMobileGameCard
import com.quizzgame.core.designsystem.mobile.media.QuizzMobileMedia
import com.quizzgame.core.ui.QuizzProgressMark
import com.quizzgame.core.ui.media.QuizzCoverColors
import com.quizzgame.core.ui.media.QuizzCoverLayout
import com.quizzgame.core.ui.tokens.QuizzCatalogDimensions
import com.quizzgame.feature.feed.mobile.R
import com.quizzgame.feature.feed.mobile.ui.tags.MobileFeedTags
import com.quizzgame.shared.catalog.domain.entity.PassingStatus
import com.quizzgame.shared.catalog.domain.entity.QuizCard
import com.quizzgame.shared.catalog.domain.entity.QuizUserState
import com.quizzgame.shared.commerce.presentation.badgeResource

@Composable
internal fun MobileQuizCard(card: QuizCard, onClick: () -> Unit, modifier: Modifier = Modifier) {
    MobileQuizCover(card, onClick, modifier.height(railCardHeight()), featured = false)
}

@Composable
internal fun MobileQuizCover(card: QuizCard, onClick: () -> Unit, modifier: Modifier, featured: Boolean) {
    val ratio = if (featured) QuizzCatalogDimensions.featuredAspectRatio else QuizzMobileLayout.COVER_ASPECT_RATIO
    val typography = MaterialTheme.typography
    val hasIndicators = card.badge != null || card.commerce.badgeResource() != null || card.user.bookmarked
    val clearance = if (hasIndicators || card.user.status != PassingStatus.NOT_STARTED) {
        with(LocalDensity.current) { maxOf(48.dp, typography.labelMedium.lineHeight.toDp() + 22.dp) }
    } else {
        0.dp
    }
    QuizzMobileGameCard(
        onClick,
        modifier.testTag(MobileFeedTags.card(card.id)),
        shape = if (featured) QuizzMobileLayout.featuredCardShape else QuizzMobileLayout.contentCardShape,
    ) {
        QuizzCoverLayout(
            aspectRatio = ratio,
            inset = if (featured) HeroCopyPadding else RailCopyPadding,
            artwork = { QuizzMobileMedia(card.image, it.testTag(MobileFeedTags.artwork(card.id)), cropToFill = true) },
            modifier = if (featured) Modifier else Modifier.weight(1f),
            topClearance = clearance,
            indicators = { MobileQuizCardIndicators(card) },
        ) {
            Text(
                card.title,
                style = if (featured) typography.headlineSmall else typography.titleMedium,
                color = QuizzCoverColors.title,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            card.subtitle?.takeIf { it.isNotBlank() }?.let {
                Text(
                    it,
                    style = typography.bodyMedium,
                    color = QuizzCoverColors.subtitle,
                    maxLines = if (featured) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BoxScope.MobileQuizCardIndicators(card: QuizCard) {
    Row(
        Modifier.align(Alignment.TopStart).fillMaxWidth().padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.weight(1f)) {
            val commerceBadge = card.commerce.badgeResource()
            if (commerceBadge != null) {
                QuizzMobileBadge(stringResource(commerceBadge))
            } else {
                card.badge?.let {
                    QuizzMobileBadge(it.text, foreground = it.foreground, background = it.background, live = it.live)
                }
            }
        }
        if (card.user.status != PassingStatus.NOT_STARTED) MobileQuizCardStatus(card.user)
        if (card.user.bookmarked) QuizzMobileFavoriteMark(stringResource(R.string.feed_bookmarked))
    }
}

@Composable
private fun MobileQuizCardStatus(user: QuizUserState) {
    val colors = MaterialTheme.colorScheme
    val completed = user.status == PassingStatus.COMPLETED
    val progress = user.progress.toFloat().coerceIn(0f, 1f)
    val description = if (completed) {
        stringResource(R.string.feed_completed)
    } else {
        stringResource(R.string.feed_in_progress, (progress * 100).toInt())
    }
    QuizzProgressMark(progress, completed, description, colors.surface, colors.primary)
}

@Composable
internal fun railCardHeight(): Dp = with(LocalDensity.current) {
    val typography = MaterialTheme.typography
    val clearance = maxOf(48.dp, typography.labelMedium.lineHeight.toDp() + 22.dp)
    val copy = typography.titleMedium.lineHeight.toDp() * 2 + typography.bodyMedium.lineHeight.toDp()
    val artwork = QuizzMobileLayout.railCardWidth / QuizzMobileLayout.COVER_ASPECT_RATIO
    // Оставляем место и для действия повтора в том же ряду при крупном шрифте.
    val retry = typography.labelMedium.lineHeight.toDp() * 2 + typography.bodyMedium.lineHeight.toDp() +
        typography.titleMedium.lineHeight.toDp()
    maxOf(artwork + maxOf(36.dp, retry - 40.dp), clearance + copy + 38.dp)
}
internal val RailCopyPadding = 10.dp
internal val HeroCopyPadding = 16.dp
