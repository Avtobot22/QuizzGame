package com.quizzgame.core.designsystem.mobile

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quizzgame.core.ui.QuizzProgressTrack

/** Сегменты показывают долю прохождения с точным заполнением внутри каждого сегмента. */
@Composable
fun QuizzMobileProgressTrack(progress: Float, modifier: Modifier = Modifier, height: Dp = 10.dp) {
    val colors = MaterialTheme.colorScheme
    val fill = Brush.verticalGradient(listOf(lerp(colors.primary, colors.onPrimary, 0.22f), colors.primary))
    QuizzProgressTrack(progress, fill, colors.surfaceContainerHighest, modifier, height)
}
