package com.quizzgame.core.designsystem.tv.media

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.tv.material3.MaterialTheme
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.core.ui.media.QuizzArtworkFade
import com.quizzgame.core.ui.media.hasCatalogArtwork
import com.quizzgame.core.ui.media.quizzArtworkFade
import com.quizzgame.core.ui.media.quizzBackdropScrim

/** Декоративный фон TV. Передний план и focus targets остаются у экрана. */
@Composable
fun QuizzTvBackdrop(
    cover: MediaSpec,
    modifier: Modifier = Modifier,
    surface: Color = MaterialTheme.colorScheme.background,
    fullBleed: Boolean = false,
) {
    val tint = cover.presentation.tint.themeColor(MaterialTheme.colorScheme.primaryContainer)
    val fallback = Brush.linearGradient(listOf(tint, lerp(tint, surface, 0.42f), surface))
    val imageFillsBackdrop = fullBleed && cover.hasCatalogArtwork()
    Box(modifier.clipToBounds().background(surface).quizzBackdropScrim(surface, imageFillsBackdrop)) {
        val fade = if (imageFillsBackdrop) QuizzArtworkFade.SOFT else QuizzArtworkFade.STRONG
        QuizzTvMedia(
            cover,
            Modifier.align(Alignment.CenterEnd).fillMaxWidth(if (imageFillsBackdrop) 1f else 0.64f).fillMaxHeight()
                .quizzArtworkFade(surface, fade),
            placeholderBrush = fallback,
            cropToFill = true,
        )
    }
}
