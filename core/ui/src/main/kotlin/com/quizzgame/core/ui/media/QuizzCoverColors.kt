package com.quizzgame.core.ui.media

import androidx.compose.ui.graphics.Color
import com.quizzgame.core.ui.tokens.QuizzPalette

/** Цвета текста поверх затемнения обложки в [QuizzCoverLayout]. */
object QuizzCoverColors {
    val title = Color.White
    val subtitle = Color.White.copy(alpha = 0.92f)
    val accessModes = Color.White.copy(alpha = 0.9f)
    val accessStatus = QuizzPalette.primary80
}
