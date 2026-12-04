package com.quizzgame.feature.library.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.designsystem.mobile.QuizzMobileSkeleton
import com.quizzgame.core.designsystem.mobile.media.quizzMobileContentCardHeight
import com.quizzgame.core.ui.QuizzCollectionRow
import com.quizzgame.core.ui.media.QuizzCollectionCardSkeleton
import com.quizzgame.core.ui.quizzCollectionColumns
import com.quizzgame.feature.library.mobile.R
import com.quizzgame.feature.library.mobile.ui.tags.MobileLibraryTags
import com.quizzgame.shared.library.presentation.LibraryGame

@Composable
internal fun LibraryGrid(modifier: Modifier, content: LazyGridScope.(Int) -> Unit) {
    val inset = QuizzMobileLayout.pageGutter
    val largeText = LocalDensity.current.fontScale >= 1.35f
    BoxWithConstraints(modifier) {
        val columns = if (largeText) 1 else quizzCollectionColumns(maxWidth - inset * 2, 145.dp, LibraryGap)
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = inset, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(LibraryGap),
            verticalArrangement = Arrangement.spacedBy(LibraryGap),
        ) { content(columns) }
    }
}

internal fun LazyGridScope.libraryGameRows(
    games: List<LibraryGame>,
    columns: Int,
    loading: Boolean,
    onEntry: (String) -> Unit,
) {
    val count = games.size + if (loading) 2 else 0
    for (offset in 0 until count step columns) {
        item(
            key = games.getOrNull(offset)?.entryId ?: "loading-$offset",
            span = { GridItemSpan(maxLineSpan) },
        ) {
            QuizzCollectionRow(columns, LibraryGap) { index ->
                val position = offset + index
                val game = games.getOrNull(position)
                if (game != null) {
                    key(game.entryId) { LibraryEntry(game, onEntry) }
                } else if (position < count) {
                    LibraryPlaceholder(position - games.size)
                }
            }
        }
    }
}

@Composable
internal fun LibrarySkeletonGrid(modifier: Modifier) {
    LibraryGrid(modifier) {
        item(span = { GridItemSpan(maxLineSpan) }) { LibraryInitialLoading(it) }
    }
}

@Composable
private fun LibraryInitialLoading(columns: Int) {
    QuizzMobileSkeleton(stringResource(R.string.library_loading)) {
        Column(verticalArrangement = Arrangement.spacedBy(LibraryGap)) {
            repeat(3) { row ->
                QuizzCollectionRow(columns, LibraryGap) { column ->
                    LibraryCardSkeleton(row * columns + column)
                }
            }
        }
    }
}

@Composable
private fun LibraryPlaceholder(index: Int) {
    QuizzMobileSkeleton(stringResource(R.string.library_loading)) { LibraryCardSkeleton(index) }
}

@Composable
private fun LibraryCardSkeleton(index: Int) {
    QuizzCollectionCardSkeleton(
        quizzMobileContentCardHeight(),
        QuizzMobileLayout.contentCardShape,
        Modifier.testTag(MobileLibraryTags.loadingCard(index)),
    )
}

private val LibraryGap = 12.dp
