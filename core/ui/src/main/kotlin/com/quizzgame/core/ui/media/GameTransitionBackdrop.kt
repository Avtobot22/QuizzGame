package com.quizzgame.core.ui.media

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.core.media.android.CatalogMediaLoader
import com.quizzgame.core.ui.status.quizzMotionEnabled
import com.quizzgame.core.ui.tokens.QuizzPalette

/** Полноэкранный фон из каталожной обложки с затемнением под текст и системные панели. */
@Composable
internal fun GameTransitionBackdrop(
    artwork: MediaSpec?,
    mediaLoader: CatalogMediaLoader?,
    tint: Color,
    modifier: Modifier = Modifier,
    wide: Boolean = false,
) {
    val surface = quizzArtworkSurface(QuizzPalette.neutral4, tint)
    val fallback = Brush.linearGradient(listOf(quizzArtworkSurface(QuizzPalette.primary30, tint), surface))
    val scrim = if (wide) Modifier.quizzBackdropScrim(surface, fullBleed = true) else Modifier.systemBarScrim(surface)
    Box(modifier.background(surface).then(scrim).quizzArtworkFade(surface, QuizzArtworkFade.EXTRA_STRONG)) {
        Crossfade(
            targetState = artwork?.takeIf(MediaSpec::hasCatalogArtwork),
            modifier = Modifier.fillMaxSize(),
            animationSpec = if (quizzMotionEnabled()) tween(GAME_TRANSITION_DURATION_MS) else snap(),
            label = "game transition artwork",
        ) { cover ->
            QuizzCatalogArtwork(
                media = cover ?: MediaSpec.Placeholder,
                mediaLoader = mediaLoader,
                primary = QuizzPalette.primary80,
                accent = QuizzPalette.tertiary80,
                modifier = Modifier.fillMaxSize(),
                placeholderBrush = fallback,
                cropToFill = true,
            )
        }
    }
}

private fun Modifier.systemBarScrim(surface: Color): Modifier = drawWithCache {
    val brush = Brush.verticalGradient(
        listOf(surface.copy(alpha = SystemBarOpacity), Color.Transparent),
        endY = size.height * SystemBarEnd,
    )
    onDrawWithContent {
        drawContent()
        drawRect(brush)
    }
}

private const val SystemBarOpacity = 0.76f
private const val SystemBarEnd = 0.18f
