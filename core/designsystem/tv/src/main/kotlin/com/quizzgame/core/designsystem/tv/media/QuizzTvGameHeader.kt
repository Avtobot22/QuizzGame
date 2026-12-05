package com.quizzgame.core.designsystem.tv.media

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.core.ui.media.QuizzArtworkFade
import com.quizzgame.core.ui.media.quizzArtworkFade
import com.quizzgame.core.ui.tokens.QuizzCatalogDimensions

/** Визуальный контекст игры. Факты и условия доступа поставляет экран. */
@Composable
fun QuizzTvGameHeader(
    cover: MediaSpec,
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    coverRatio: Float = QuizzCatalogDimensions.artworkAspectRatio,
    details: @Composable () -> Unit = {},
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        QuizzTvMedia(
            cover,
            Modifier.fillMaxWidth().aspectRatio(coverRatio)
                .quizzArtworkFade(MaterialTheme.colorScheme.background, QuizzArtworkFade.MEDIUM),
            cropToFill = true,
        )
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
        description?.takeIf { it.isNotBlank() }?.let {
            Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
        details()
    }
}
