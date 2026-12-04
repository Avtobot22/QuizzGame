package com.quizzgame.core.designsystem.tv.media

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import com.quizzgame.core.ui.tokens.QuizzCatalogDimensions
import com.quizzgame.core.ui.tokens.QuizzTvLayout

/** Размер обложек ленты и их скелетонов с запасом под фактический масштаб шрифта. */
@Composable
fun quizzTvCoverHeight(): Dp = with(LocalDensity.current) {
    val typography = MaterialTheme.typography
    val text = typography.titleMedium.lineHeight.toDp() * 2 + typography.bodyMedium.lineHeight.toDp()
    val status = typography.labelMedium.lineHeight.toDp() * 2
    maxOf(QuizzTvLayout.cardWidth.dp / QuizzCatalogDimensions.artworkAspectRatio, text + status + 60.dp)
}
