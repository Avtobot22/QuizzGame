package com.quizzgame.core.ui.status

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.graphicsLayer

const val QUIZZ_STATUS_CHANGE_MS = 160

private const val SYNC_REVOLUTION_MS = 1800

/** Показывает, что соединение восстанавливается. При отключённых анимациях значок статичен. */
@Composable
fun Modifier.quizzStatusIconMotion(icon: QuizzStatusIcon): Modifier {
    if (icon != QuizzStatusIcon.SYNC || !quizzMotionEnabled()) return this

    val transition = rememberInfiniteTransition(label = "reconnecting")
    val angle = transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(SYNC_REVOLUTION_MS, easing = LinearEasing)),
        label = "reconnecting-rotation",
    )
    return graphicsLayer { rotationZ = angle.value }
}

/** Учитывает системный масштаб анимаций Compose. */
@Composable
fun quizzMotionEnabled(): Boolean =
    rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor != 0f
