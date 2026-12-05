package com.quizzgame.core.designsystem.tv.media

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import com.quizzgame.core.ui.tokens.QuizzDimensions

/** Основа карточки каталога. Данные, оформление обложки и действия задаёт экран. */
@Composable
fun QuizzTvGameCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f),
    focusColor: Color = MaterialTheme.colorScheme.primary,
    shape: Shape = QuizzTvGameCardShape,
    focusedContainerColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = ClickableSurfaceDefaults.shape(shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = containerColor,
            contentColor = colors.onSurface,
            focusedContainerColor = focusedContainerColor ?: lerp(colors.surface, colors.surfaceVariant, 0.6f),
            focusedContentColor = colors.onSurface,
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = QuizzDimensions.tvFocusScaleCard),
        border = ClickableSurfaceDefaults.border(
            focusedBorder = Border(BorderStroke(2.dp, focusColor), shape = shape),
        ),
    ) { Column(content = content) }
}

val QuizzTvGameCardShape = RoundedCornerShape(10.dp)
