package com.quizzgame.feature.feed.tv.ui.card

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.tv.material3.MaterialTheme
import com.quizzgame.core.designsystem.tv.media.QuizzTvBadge
import com.quizzgame.core.ui.QuizzProgressMark
import com.quizzgame.feature.feed.tv.R
import com.quizzgame.shared.catalog.domain.entity.PassingStatus
import com.quizzgame.shared.catalog.domain.entity.QuizCard
import com.quizzgame.shared.commerce.presentation.badgeResource

@Composable
internal fun TvQuizBadgeOverlay(card: QuizCard, modifier: Modifier = Modifier) {
    Box(modifier) {
        val commerceBadge = card.commerce.badgeResource()
        if (commerceBadge != null) {
            QuizzTvBadge(stringResource(commerceBadge), live = false)
        } else {
            card.badge?.let {
                QuizzTvBadge(it.text, it.live, foreground = it.foreground, background = it.background)
            }
        }
    }
}

@Composable
internal fun TvQuizProgress(card: QuizCard, modifier: Modifier = Modifier) {
    if (card.user.status == PassingStatus.NOT_STARTED) return
    val colors = MaterialTheme.colorScheme
    val complete = card.user.status == PassingStatus.COMPLETED
    val progress = card.user.progress.toFloat().coerceIn(0f, 1f)
    val label = if (complete) {
        stringResource(R.string.feed_quiz_completed)
    } else {
        stringResource(R.string.feed_quiz_progress, (progress * 100).toInt())
    }
    QuizzProgressMark(progress, complete, label, colors.surface, colors.primary, modifier)
}
