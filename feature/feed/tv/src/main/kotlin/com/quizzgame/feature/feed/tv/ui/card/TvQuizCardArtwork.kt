package com.quizzgame.feature.feed.tv.ui.card

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import com.quizzgame.core.designsystem.tv.media.QuizzTvBadge
import com.quizzgame.core.ui.status.QuizzStatusIcon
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
    Box(
        modifier.size(32.dp).background(colors.surface, CircleShape).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        if (complete) {
            Icon(painterResource(QuizzStatusIcon.CHECK.resource), null, Modifier.size(18.dp), tint = colors.primary)
        } else {
            QuizProgressRing(progress, Modifier.size(18.dp))
        }
    }
}

@Composable
private fun QuizProgressRing(progress: Float, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier) {
        val stroke = 2.dp.toPx()
        val diameter = size.minDimension - stroke
        val margin = Offset(stroke / 2, stroke / 2)
        drawCircle(colors.onSurface.copy(alpha = 0.25f), radius = diameter / 2, style = Stroke(stroke))
        drawArc(
            colors.primary,
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            topLeft = margin,
            size = Size(diameter, diameter),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
    }
}
