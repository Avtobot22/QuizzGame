package com.quizzgame.feature.room.tv.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import com.quizzgame.core.ui.status.quizzMotionEnabled
import kotlin.math.PI
import kotlin.math.sin

@Composable
internal fun TvWaitingPlayersArtwork(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val phase = if (quizzMotionEnabled()) {
        rememberInfiniteTransition(label = "waiting-players").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(WAIT_CYCLE_MS, easing = LinearEasing)),
            label = "waiting-players-pulse",
        )
    } else {
        remember { mutableFloatStateOf(0.25f) }
    }
    Canvas(modifier) {
        val radius = minOf(32.dp.toPx(), size.height * 0.2f, size.width * 0.085f)
        for (slot in -1..1) {
            val wave = ((sin((phase.value + slot * 0.16) * 2 * PI) + 1) * 0.5).toFloat()
            val point = center + Offset(slot * radius * 2.65f, 0f)
            drawCircle(primary.copy(alpha = 0.035f + 0.045f * wave), radius * (0.88f + 0.12f * wave), point)
            drawCircle(primary.copy(alpha = 0.11f), radius, point, style = Stroke(1.dp.toPx()))
            drawCircle(primary.copy(alpha = 0.16f), radius * 0.10f, point)
        }
    }
}

private const val WAIT_CYCLE_MS = 3600
