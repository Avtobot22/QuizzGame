package com.quizzgame.core.ui.media

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.quizzgame.core.ui.quizzSkeleton
import com.quizzgame.core.ui.tokens.QuizzCatalogDimensions

/** Композиция полноформатной обложки. Внешняя карточка задаёт форму и действие. */
@Composable
fun QuizzCoverLayout(
    aspectRatio: Float,
    inset: Dp,
    artwork: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
    topClearance: Dp = 0.dp,
    indicators: @Composable BoxScope.() -> Unit = {},
    copy: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier.fillMaxWidth()) {
        Spacer(Modifier.fillMaxWidth().aspectRatio(aspectRatio))
        artwork(Modifier.matchParentSize())
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(top = topClearance)
                .quizzCoverScrim(CopyFeather)
                .padding(start = inset, top = CopyFeather, end = inset, bottom = inset),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            content = copy,
        )
        indicators()
    }
}

private val CopyFeather = 24.dp

/** Базовая высота карточек коллекции, общая для обычного содержимого и загрузки. */
@Composable
fun quizzCollectionCardHeight(
    titleLineHeight: TextUnit,
    modeLineHeight: TextUnit,
    statusLineHeight: TextUnit,
    artworkClearance: Dp,
): Dp = with(LocalDensity.current) {
    artworkClearance + CopyFeather + 24.dp +
        titleLineHeight.toDp() * 2 + modeLineHeight.toDp() + statusLineHeight.toDp() * 2
}

/** Нейтральный силуэт карточки с теми же ограничениями, что у загруженной обложки. */
@Composable
fun QuizzCollectionCardSkeleton(minHeight: Dp, shape: Shape, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().heightIn(min = minHeight).quizzSkeleton(shape)) {
        Spacer(Modifier.fillMaxWidth().aspectRatio(QuizzCatalogDimensions.artworkAspectRatio))
    }
}
