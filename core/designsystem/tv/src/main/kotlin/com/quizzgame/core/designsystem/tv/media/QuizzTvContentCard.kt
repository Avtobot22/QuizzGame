package com.quizzgame.core.designsystem.tv.media

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.core.ui.media.QuizzCoverLayout
import com.quizzgame.core.ui.media.quizzArtworkSurface
import com.quizzgame.core.ui.media.quizzCollectionCardHeight
import com.quizzgame.core.ui.tokens.QuizzCatalogDimensions

/** Обложка и данные в общей форме. Фокус отмечен рамкой вокруг всей карточки. */
@Composable
fun QuizzTvContentCard(
    cover: MediaSpec,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val base = lerp(colors.surface, colors.surfaceVariant, 0.34f)
    val surface = quizzArtworkSurface(base, cover.presentation.tint.themeColor(base))
    QuizzTvGameCard(onClick, modifier, containerColor = surface, focusedContainerColor = surface) {
        QuizzCoverLayout(
            aspectRatio = QuizzCatalogDimensions.artworkAspectRatio,
            inset = 12.dp,
            artwork = {
                QuizzTvMedia(
                    cover,
                    it,
                    placeholderBrush = Brush.linearGradient(listOf(colors.primaryContainer, surface)),
                    cropToFill = true,
                )
            },
            modifier = Modifier.heightIn(min = quizzTvContentCardHeight()).fillMaxHeight(),
            topClearance = ArtworkClearance,
            copy = content,
        )
    }
}

/** Высота карточки и её скелетона на текущем масштабе текста. */
@Composable
fun quizzTvContentCardHeight(): Dp {
    val typography = MaterialTheme.typography
    return quizzCollectionCardHeight(
        typography.titleMedium.lineHeight,
        typography.bodyMedium.lineHeight,
        typography.labelMedium.lineHeight,
        ArtworkClearance,
    )
}

private val ArtworkClearance = 68.dp
