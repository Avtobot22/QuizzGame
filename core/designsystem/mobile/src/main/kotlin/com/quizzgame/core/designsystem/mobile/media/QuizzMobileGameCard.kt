package com.quizzgame.core.designsystem.mobile.media

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout

/** Основа карточки каталога. Данные, оформление обложки и действия задаёт экран. */
@Composable
fun QuizzMobileGameCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = QuizzMobileLayout.contentCardShape,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Card(
        onClick,
        modifier,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor, contentColor = colors.onSurface),
        content = content,
    )
}
