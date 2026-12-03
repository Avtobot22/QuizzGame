package com.quizzgame.core.designsystem.mobile.media

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.media.MediaSpec

/** Визуальный контекст игры. Факты и условия доступа поставляет экран. */
@Composable
fun QuizzMobileGameHeader(
    cover: MediaSpec,
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    coverRatio: Float = QuizzMobileLayout.COVER_ASPECT_RATIO,
    details: @Composable () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        QuizzMobileHero(cover, aspectRatio = coverRatio)
        Text(title, Modifier.semantics { heading() }, style = typography.headlineMedium)
        description?.takeIf { it.isNotBlank() }?.let {
            Text(it, color = colors.onSurfaceVariant, style = typography.bodyMedium)
        }
        details()
    }
}
