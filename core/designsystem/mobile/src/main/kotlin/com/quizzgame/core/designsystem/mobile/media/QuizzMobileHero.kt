package com.quizzgame.core.designsystem.mobile.media

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.core.ui.media.QuizzArtworkFade
import com.quizzgame.core.ui.media.quizzArtworkFade
import com.quizzgame.core.ui.media.quizzArtworkSurface

/** Полноширинная обложка растворяется в фактическом фоне экрана. */
@Composable
fun QuizzMobileHero(
    cover: MediaSpec,
    modifier: Modifier = Modifier,
    aspectRatio: Float = QuizzMobileLayout.COVER_ASPECT_RATIO,
    surface: Color = MaterialTheme.colorScheme.background,
    overlay: @Composable BoxScope.() -> Unit = {},
) {
    val atmosphere = quizzArtworkSurface(surface, cover.presentation.tint.themeColor(surface))
    Box(modifier.fillMaxWidth().aspectRatio(aspectRatio)) {
        QuizzMobileMedia(
            cover,
            Modifier.matchParentSize().quizzArtworkFade(surface, QuizzArtworkFade.MEDIUM),
            placeholderBrush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primaryContainer, atmosphere)),
            cropToFill = true,
        )
        overlay()
    }
}
