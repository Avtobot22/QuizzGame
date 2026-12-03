package com.quizzgame.feature.library.tv.ui

import androidx.compose.runtime.Composable
import com.quizzgame.core.designsystem.tv.media.QuizzTvGameCardShape
import com.quizzgame.core.designsystem.tv.media.quizzTvContentCardHeight
import com.quizzgame.core.ui.media.QuizzCollectionCardSkeleton

@Composable
internal fun LibraryCardSkeleton() {
    QuizzCollectionCardSkeleton(quizzTvContentCardHeight(), QuizzTvGameCardShape)
}
