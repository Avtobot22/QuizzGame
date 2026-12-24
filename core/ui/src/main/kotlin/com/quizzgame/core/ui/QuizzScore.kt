package com.quizzgame.core.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.quizzgame.core.ui.tokens.withTabularNumbers
import kotlin.math.roundToLong

/** Одна шкала времени для всех игроков. Прокрутка таблицы не запускает начисление повторно. */
@Composable
fun rememberScoreProgress(phaseId: Any, enabled: Boolean): State<Float> {
    val animateScore = enabled && !LocalInspectionMode.current
    val progress = rememberSaveable(phaseId, animateScore) { mutableFloatStateOf(if (animateScore) 0f else 1f) }
    LaunchedEffect(progress) {
        if (progress.floatValue < 1f) {
            animate(progress.floatValue, 1f, animationSpec = tween(850, easing = FastOutSlowInEasing)) { value, _ ->
                progress.floatValue = value
            }
        }
    }
    return progress
}

/** Показывает подтверждённый итог. Для озвучивания доступна только конечная сумма. */
@Composable
fun QuizzScore(
    total: Long,
    award: Long?,
    progress: State<Float>,
    style: TextStyle,
    modifier: Modifier = Modifier,
    label: @Composable (Long) -> String,
) {
    val fraction = if (award != null && award > 0) progress.value else 1f
    val finalText = AnnotatedString(label(total))
    BasicText(
        text = label(displayedScore(total, award, fraction)),
        style = style.withTabularNumbers(),
        modifier = modifier.clearAndSetSemantics { text = finalText }.graphicsLayer {
            val pulse = 4f * fraction * (1f - fraction)
            scaleX = 1f + 0.06f * pulse
            scaleY = scaleX
        },
    )
}

/** Прибавка появляется над строкой и опускается к новому итогу. */
fun Modifier.quizzAwardMotion(progress: State<Float>): Modifier = graphicsLayer {
    val fraction = progress.value
    alpha = (fraction * FADE_SPEED).coerceAtMost(1f)
    translationY = -size.height * RISE * (1f - fraction)
}

/** Длина линии показывает отношение текущих очков игрока к итоговому счёту лидера. */
fun Modifier.quizzScoreLine(
    total: Long,
    award: Long?,
    leadingScore: Long,
    progress: State<Float>,
    color: Color,
): Modifier = drawBehind {
    if (leadingScore <= 0L) return@drawBehind
    val current = displayedScore(total, award, progress.value)
    if (current <= 0L) return@drawBehind
    val inset = 16.dp.toPx()
    val width = (size.width - 2 * inset).coerceAtLeast(0f)
    val ratio = (current.toFloat() / leadingScore).coerceAtMost(1f)
    val y = size.height - 2.dp.toPx()
    drawLine(color, Offset(inset, y), Offset(inset + width * ratio, y), 3.dp.toPx(), StrokeCap.Round)
}

private fun displayedScore(total: Long, award: Long?, fraction: Float): Long =
    total - ((award ?: 0L) * (1.0 - fraction)).roundToLong()

private const val FADE_SPEED = 4f
private const val RISE = 0.6f
