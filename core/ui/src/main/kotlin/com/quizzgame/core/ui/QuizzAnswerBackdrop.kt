package com.quizzgame.core.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** Подсветка вариантов ответа без подсказки о правильности ответа. */
fun Modifier.quizzAnswerBackdrop(accent: Color): Modifier = drawBehind {
    val center = Offset(size.width / 2f, size.height * LIGHT_POSITION)
    val colors = listOf(accent.copy(alpha = LIGHT_ALPHA), Color.Transparent)
    drawRect(Brush.radialGradient(colors, center, size.maxDimension))
    val origin = Offset(size.width, size.height)
    repeat(RING_COUNT) { index ->
        drawCircle(
            accent.copy(alpha = RING_ALPHA),
            size.minDimension * (index + 1) * RING_STEP,
            origin,
            style = Stroke(2.dp.toPx()),
        )
    }
}

private const val LIGHT_ALPHA = 0.14f
private const val LIGHT_POSITION = 0.35f
private const val RING_ALPHA = 0.10f
private const val RING_COUNT = 4
private const val RING_STEP = 0.13f
