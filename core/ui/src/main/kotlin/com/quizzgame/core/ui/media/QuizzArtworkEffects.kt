package com.quizzgame.core.ui.media

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.quizzgame.core.ui.tokens.QuizzTvLayout

/** Локальная поверхность игры на основе уже доступного цвета оформления. */
fun quizzArtworkSurface(surface: Color, tint: Color): Color {
    val strength = if (surface.luminance() > LightSurfaceThreshold) LightTintStrength else DarkTintStrength
    return tint.copy(alpha = tint.alpha * strength).compositeOver(surface)
}

/** Конечный цвет совпадает с поверхностью, в которую переходит обложка. */
fun Modifier.quizzArtworkFade(surface: Color, fade: QuizzArtworkFade): Modifier = drawWithCache {
    val brush = Brush.verticalGradient(
        fade.start to surface.copy(alpha = 0f),
        FadeOpaqueStop to surface,
        endY = size.height,
    )
    onDrawWithContent {
        drawContent()
        drawRect(brush)
    }
}

/** Защищает текст под градиентом. Текст следует размещать ниже верхних 24 dp. */
internal fun Modifier.quizzCoverScrim(feather: Dp): Modifier = drawWithCache {
    val shade = Color.Black.copy(alpha = CoverScrimOpacity)
    val brush = Brush.verticalGradient(listOf(Color.Transparent, shade), endY = feather.toPx())
    onDrawBehind { drawRect(brush) }
}

/** Освобождает ведущую сторону TV-экрана для текста и сохраняет сюжет справа. */
fun Modifier.quizzBackdropScrim(surface: Color, fullBleed: Boolean = false): Modifier = drawWithCache {
    val leading = if (layoutDirection == LayoutDirection.Ltr) 0f else size.width
    val trailing = size.width - leading
    val protected = if (fullBleed) surface.copy(alpha = FeaturedCopyOpacity) else surface
    val edge = if (fullBleed) surface.copy(alpha = FeaturedEdgeOpacity) else surface
    val copyInset = (QuizzTvLayout.featuredContentInset.dp.toPx() / size.width).coerceIn(0f, FeaturedCopyEnd)
    val transition = if (fullBleed) BackdropCopyEnd else BackdropTransitionEnd
    val horizontal = Brush.linearGradient(
        0f to edge,
        copyInset to protected,
        FeaturedCopyEnd to protected,
        transition to surface.copy(alpha = BackdropTransitionOpacity),
        1f to surface.copy(alpha = BackdropEdgeOpacity),
        start = Offset(leading, 0f),
        end = Offset(trailing, 0f),
    )
    onDrawWithContent {
        drawContent()
        drawRect(horizontal)
    }
}

private const val LightSurfaceThreshold = 0.5f
private const val LightTintStrength = 0.1f
private const val DarkTintStrength = 0.14f
private const val FadeOpaqueStop = 0.975f
private const val CoverScrimOpacity = 0.76f
private const val FeaturedCopyOpacity = 0.82f
private const val FeaturedEdgeOpacity = 0.3f
private const val FeaturedCopyEnd = 0.42f
private const val BackdropCopyEnd = 0.49f
private const val BackdropTransitionEnd = 0.70f
private const val BackdropTransitionOpacity = 0.74f
private const val BackdropEdgeOpacity = 0.06f
