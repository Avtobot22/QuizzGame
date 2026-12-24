package com.quizzgame.core.designsystem.mobile

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.tokens.withTabularNumbers

/** Мягкий фон основного блока страницы. Размер и отступы задаёт экран. */
@Composable
fun Modifier.quizzMobileHighlight(): Modifier {
    val colors = MaterialTheme.colorScheme
    val tint = lerp(colors.surfaceContainer, colors.primaryContainer, 0.48f)
    return clip(MaterialTheme.shapes.extraLarge)
        .background(Brush.linearGradient(listOf(tint, colors.surfaceContainerLow)))
}

/** Короткая характеристика с декоративной пиктограммой. */
@Composable
fun QuizzMobileFact(@DrawableRes icon: Int, label: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    QuizzIconLabel(
        icon,
        modifier.background(colors.surfaceContainerHigh, MaterialTheme.shapes.small)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        iconSize = 16.dp,
        gap = 6.dp,
        tint = colors.primary,
    ) {
        Text(label, color = colors.onSurface, style = MaterialTheme.typography.labelLarge.withTabularNumbers())
    }
}
