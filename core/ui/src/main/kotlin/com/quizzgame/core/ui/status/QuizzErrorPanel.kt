package com.quizzgame.core.ui.status

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Поверхность ошибки с вертикальной компоновкой для слота карточки. */
@Composable
fun QuizzErrorPanel(
    modifier: Modifier = Modifier,
    shape: Shape,
    surface: Color,
    accent: Color,
    icon: QuizzStatusIcon?,
    inset: Dp,
    iconSize: Dp,
    actions: @Composable () -> Unit = {},
    trailing: (@Composable () -> Unit)? = null,
    stacked: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(lerp(surface, accent, 0.1f), surface)), shape)
            .border(1.dp, accent.copy(alpha = 0.18f), shape)
            .padding(horizontal = inset, vertical = inset / 2),
        horizontalAlignment = if (stacked) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(if (stacked) 4.dp else inset / 2, Alignment.CenterVertically),
    ) {
        if (stacked) {
            if (icon != null) ErrorPanelIcon(icon, accent, iconSize)
            Column(
                Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                content = content,
            )
            trailing?.invoke()
        } else {
            ErrorPanelCopy(inset / 2, trailing, content) {
                if (icon != null) ErrorPanelIcon(icon, accent, iconSize)
            }
        }
        actions()
    }
}

@Composable
private fun ErrorPanelCopy(
    gap: Dp,
    trailing: (@Composable () -> Unit)?,
    content: @Composable ColumnScope.() -> Unit,
    leading: @Composable () -> Unit = {},
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(gap * 2),
        verticalAlignment = if (trailing != null) Alignment.CenterVertically else Alignment.Top,
    ) {
        leading()
        Column(
            Modifier.weight(1f).align(Alignment.CenterVertically).semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(gap),
            content = content,
        )
        trailing?.invoke()
    }
}

@Composable
private fun ErrorPanelIcon(icon: QuizzStatusIcon, color: Color, size: Dp) {
    Image(
        painterResource(icon.resource),
        contentDescription = null,
        modifier = Modifier.size(size).quizzStatusIconMotion(icon),
        colorFilter = ColorFilter.tint(color),
    )
}
