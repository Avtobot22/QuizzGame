package com.quizzgame.core.ui.media

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.quizzgame.core.ui.quizzSkeleton
import com.quizzgame.core.ui.tokens.QuizzCatalogDimensions

/** Обложка, заголовок и подзаголовок в общей группе загрузки экрана. */
@Composable
fun QuizzGameHeaderSkeleton(
    coverShape: Shape,
    modifier: Modifier = Modifier,
    coverRatio: Float = QuizzCatalogDimensions.artworkAspectRatio,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(coverRatio).quizzSkeleton(coverShape))
        Box(Modifier.fillMaxWidth(0.48f).height(28.dp).quizzSkeleton())
        Box(Modifier.fillMaxWidth(0.85f).height(16.dp).quizzSkeleton())
    }
}
