package com.quizzgame.core.designsystem.mobile.media

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.core.ui.media.QuizzCoverLayout
import com.quizzgame.core.ui.media.quizzArtworkSurface
import com.quizzgame.core.ui.media.quizzCollectionCardHeight

/** Игра с обложкой и читаемой нижней поверхностью. У всей карточки одно действие. */
@Composable
fun QuizzMobileContentCard(
    cover: MediaSpec,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val base = colors.surfaceContainerLow
    val surface = quizzArtworkSurface(base, cover.presentation.tint.themeColor(base))
    QuizzMobileGameCard(onClick, modifier, containerColor = surface) {
        QuizzCoverLayout(
            aspectRatio = QuizzMobileLayout.COVER_ASPECT_RATIO,
            inset = 12.dp,
            artwork = {
                QuizzMobileMedia(
                    cover,
                    it,
                    placeholderBrush = Brush.linearGradient(listOf(colors.primaryContainer, surface)),
                    cropToFill = true,
                )
            },
            modifier = Modifier.heightIn(min = quizzMobileContentCardHeight()).fillMaxHeight(),
            topClearance = ArtworkClearance,
            copy = content,
        )
    }
}

/** Высота карточки и её скелетона на текущем масштабе текста. */
@Composable
fun quizzMobileContentCardHeight(): Dp {
    val typography = MaterialTheme.typography
    return quizzCollectionCardHeight(
        typography.titleMedium.lineHeight,
        typography.bodyMedium.lineHeight,
        typography.labelMedium.lineHeight,
        ArtworkClearance,
    )
}

private val ArtworkClearance = 56.dp
