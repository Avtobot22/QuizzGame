package com.quizzgame.core.ui.status

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import com.quizzgame.core.ui.R

/** Иллюстрация запуска. В ожидании движется дуга, после подтверждения появляется галочка. */
@Composable
fun QuizzGameLaunchArtwork(
    started: Boolean,
    primary: Color,
    modifier: Modifier = Modifier,
) {
    val motion = quizzMotionEnabled()
    val phase = launchOrbit(motion && !started)
    val reveal = remember(started, motion) { Animatable(if (motion && started) 0f else 1f) }
    LaunchedEffect(reveal) {
        if (motion && started) reveal.animateTo(1f, tween(LAUNCH_CONFIRM_MS))
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val radius = size.minDimension * 0.43f
            val stroke = Stroke(width = radius * 0.035f, cap = StrokeCap.Round)
            drawCircle(
                Brush.radialGradient(listOf(primary.copy(alpha = 0.22f), Color.Transparent), center),
                radius = size.minDimension / 2f,
            )
            drawCircle(primary.copy(alpha = 0.14f), radius, style = stroke)
            drawCircle(primary.copy(alpha = 0.12f), radius * 0.71f)
            drawArc(
                color = primary,
                startAngle = if (started) -90f else phase.value * 360f - 90f,
                sweepAngle = if (started) 360f * reveal.value else 108f,
                useCenter = false,
                topLeft = center - Offset(radius, radius),
                size = Size(radius * 2f, radius * 2f),
                style = stroke,
            )
        }
        Image(
            painterResource(if (started) R.drawable.ic_quizz_check else R.drawable.ic_quizz_monochrome),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(if (started) 0.39f else 0.56f).graphicsLayer {
                val progress = reveal.value
                alpha = 0.45f + 0.55f * progress
                scaleX = 0.86f + 0.14f * progress
                scaleY = scaleX
            },
            colorFilter = ColorFilter.tint(primary),
        )
    }
}

@Composable
private fun launchOrbit(animated: Boolean): State<Float> {
    if (!animated) return remember { mutableFloatStateOf(0.12f) }
    val transition = rememberInfiniteTransition(label = "game-launch")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(LAUNCH_ORBIT_MS, easing = LinearEasing)),
        label = "game-launch-orbit",
    )
}

private const val LAUNCH_ORBIT_MS = 2100
private const val LAUNCH_CONFIRM_MS = 260
