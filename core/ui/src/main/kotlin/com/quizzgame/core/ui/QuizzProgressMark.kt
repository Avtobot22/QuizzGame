package com.quizzgame.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Индикатор на обложке. Галочка означает подтверждённое завершение, даже если доля не передана. */
@Composable
fun QuizzProgressMark(
    progress: Float,
    completed: Boolean,
    label: String,
    container: Color,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier.size(32.dp).background(container, CircleShape).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        if (completed) {
            Image(
                painterResource(R.drawable.ic_quizz_check),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                colorFilter = ColorFilter.tint(accent),
            )
        } else {
            QuizProgressRing(progress.coerceIn(0f, 1f), accent, Modifier.size(18.dp))
        }
    }
}

@Composable
private fun QuizProgressRing(progress: Float, accent: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val stroke = 2.dp.toPx()
        val diameter = size.minDimension - stroke
        val margin = Offset(stroke / 2, stroke / 2)
        drawCircle(accent.copy(alpha = 0.25f), radius = diameter / 2, style = Stroke(stroke))
        drawArc(
            accent,
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            topLeft = margin,
            size = Size(diameter, diameter),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
    }
}
