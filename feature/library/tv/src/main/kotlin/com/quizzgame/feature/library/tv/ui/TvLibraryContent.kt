package com.quizzgame.feature.library.tv.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvActionLabel
import com.quizzgame.core.designsystem.tv.QuizzTvButton
import com.quizzgame.core.designsystem.tv.QuizzTvButtonStyle
import com.quizzgame.core.designsystem.tv.QuizzTvRefreshButton
import com.quizzgame.core.designsystem.tv.QuizzTvScreenScaffold
import com.quizzgame.core.designsystem.tv.QuizzTvSkeleton
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.core.ui.QuizzCollectionRow
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.quizzCollectionColumns
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.tokens.QuizzTvLayout
import com.quizzgame.feature.library.tv.R
import com.quizzgame.feature.library.tv.presentation.TvLibraryIntent
import com.quizzgame.feature.library.tv.presentation.TvLibraryOperation
import com.quizzgame.feature.library.tv.presentation.TvLibraryState
import com.quizzgame.feature.library.tv.ui.tags.TvLibraryTags
import com.quizzgame.shared.library.presentation.LibraryFilter
import com.quizzgame.shared.library.presentation.LibraryGame
import com.quizzgame.shared.library.presentation.collection
import com.quizzgame.shared.library.presentation.hasPurchaseAndRental

@Composable
internal fun TvLibraryContent(
    state: TvLibraryState,
    onIntent: (TvLibraryIntent) -> Unit,
    onSignIn: () -> Unit,
    onEntry: (String) -> Unit,
    requestFocus: Boolean = false,
    onCatalog: () -> Unit = {},
) {
    val title = stringResource(R.string.library_title)
    val focus = remember { FocusRequester() }
    val gridModifier = Modifier.focusRequester(focus).focusRestorer()
    TvEntryFocus(focus, requestFocus && state is TvLibraryState.Content)
    QuizzTvScreenScaffold(topBar = {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = QuizzTvLayout.screenInset.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
            if (state is TvLibraryState.Content) LibraryToolbarActions(state.operation, onIntent)
        }
    }) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).testTag(TvLibraryTags.ROOT),
            contentAlignment = Alignment.Center,
        ) {
            val grid = gridModifier.widthIn(max = 1180.dp).fillMaxSize()
            when (state) {
                TvLibraryState.Loading -> LibrarySkeletonGrid(grid)
                TvLibraryState.SignInRequired -> LibrarySignIn(onSignIn)
                is TvLibraryState.Failed -> LibraryLoadFailure(state.reason) { onIntent(TvLibraryIntent.RELOAD) }
                is TvLibraryState.Content -> LibraryCollection(
                    state,
                    onIntent,
                    onEntry = { entry ->
                        focus.saveFocusedChild()
                        onEntry(entry)
                    },
                    onCatalog = onCatalog,
                    modifier = grid,
                )
            }
        }
    }
}

@Composable
private fun LibraryCollection(
    state: TvLibraryState.Content,
    onIntent: (TvLibraryIntent) -> Unit,
    onEntry: (String) -> Unit,
    onCatalog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var filter by rememberSaveable { mutableStateOf(LibraryFilter.ALL) }
    val canFilter = state.nextCursor != null || remember(state.items) { state.items.hasPurchaseAndRental() }
    val selected = filter.takeIf { canFilter } ?: LibraryFilter.ALL
    val games = remember(state.items, selected) { state.items.collection(selected) }
    LibraryGrid(modifier) { columns ->
        if (canFilter) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                val total = if (state.nextCursor == null) state.items.collection(LibraryFilter.ALL).size else null
                LibraryFilters(selected, total) { filter = it }
            }
        }
        libraryMessages(state)
        if (games.isEmpty() && state.nextCursor == null) {
            item(span = { GridItemSpan(maxLineSpan) }) { LibraryEmpty(onCatalog) }
        }
        val showCatalog = games.isNotEmpty() && selected == LibraryFilter.ALL && state.nextCursor == null
        val loading = state.operation == TvLibraryOperation.LOAD_MORE
        libraryGameRows(games, columns, onEntry, onCatalog.takeIf { showCatalog }, loading)
        if (!loading && state.nextCursor != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                QuizzTvButton(
                    { onIntent(TvLibraryIntent.LOAD_MORE) },
                    enabled = state.operation == null,
                    style = QuizzTvButtonStyle.SECONDARY,
                ) { Text(stringResource(R.string.library_more)) }
            }
        }
    }
}

private fun LazyGridScope.libraryGameRows(
    games: List<LibraryGame>,
    columns: Int,
    onEntry: (String) -> Unit,
    onCatalog: (() -> Unit)?,
    loading: Boolean,
) {
    val extraCells = if (loading) 2 else if (onCatalog != null) 1 else 0
    val cellCount = games.size + extraCells
    for (offset in 0 until cellCount step columns) {
        item(key = games.getOrNull(offset)?.entryId ?: "extra-$offset", span = { GridItemSpan(maxLineSpan) }) {
            QuizzCollectionRow(columns, LibraryGap) { index ->
                val position = offset + index
                val game = games.getOrNull(position)
                if (game != null) {
                    key(game.entryId) { LibraryEntry(game, onEntry) }
                } else if (onCatalog != null && position == games.size) {
                    LibraryCatalogTile(onCatalog)
                } else if (loading && position < cellCount) {
                    QuizzTvSkeleton(stringResource(R.string.library_loading)) { LibraryCardSkeleton() }
                }
            }
        }
    }
}

private fun LazyGridScope.libraryMessages(state: TvLibraryState.Content) {
    val problem = state.problem
    if (problem == null && !state.restored) return
    item(key = "library-feedback", span = { GridItemSpan(maxLineSpan) }) {
        val colors = MaterialTheme.colorScheme
        val tint = if (problem != null) colors.error else colors.onSurfaceVariant
        val icon = if (problem != null) QuizzStatusIcon.GENERIC else QuizzStatusIcon.CHECK
        QuizzIconLabel(
            icon.resource,
            Modifier.padding(vertical = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
            iconSize = 16.dp,
            tint = tint,
            alignment = Alignment.Start,
        ) {
            val text = if (problem != null) {
                libraryProblemMessage(problem)
            } else {
                stringResource(R.string.library_restored)
            }
            Text(text, color = tint, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun LibraryFilters(current: LibraryFilter, total: Int?, onSelect: (LibraryFilter) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LibraryFilter.entries.forEach { value ->
            QuizzTvButton(
                onClick = { onSelect(value) },
                style = if (current == value) QuizzTvButtonStyle.PRIMARY else QuizzTvButtonStyle.SECONDARY,
                modifier = Modifier.semantics { selected = current == value },
            ) {
                val label = if (value == LibraryFilter.ALL && total != null) {
                    stringResource(R.string.library_all_count, total)
                } else {
                    stringResource(value.label())
                }
                QuizzTvActionLabel(label)
            }
        }
    }
}

private fun LibraryFilter.label(): Int = when (this) {
    LibraryFilter.ALL -> R.string.library_all
    LibraryFilter.OWNED -> R.string.library_purchased
    LibraryFilter.RENTED -> R.string.library_rented
}

@Composable
private fun LibraryToolbarActions(operation: TvLibraryOperation?, onIntent: (TvLibraryIntent) -> Unit) {
    val refreshing = operation == TvLibraryOperation.REFRESH
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        QuizzTvRefreshButton(
            stringResource(if (refreshing) R.string.library_refreshing else R.string.library_reload),
            { onIntent(TvLibraryIntent.RELOAD) },
            Modifier.testTag(TvLibraryTags.REFRESH),
            enabled = operation == null,
            refreshing = refreshing,
        )
        LibraryRestore(operation, onIntent)
    }
}

@Composable
private fun LibraryRestore(operation: TvLibraryOperation?, onIntent: (TvLibraryIntent) -> Unit) {
    val label = if (operation == TvLibraryOperation.RESTORE) R.string.library_restoring else R.string.library_restore
    QuizzTvButton(
        { onIntent(TvLibraryIntent.RESTORE) },
        Modifier.testTag(TvLibraryTags.RESTORE),
        style = QuizzTvButtonStyle.QUIET,
        enabled = operation == null,
    ) {
        Text(stringResource(label))
    }
}

@Composable
private fun LibraryGrid(modifier: Modifier, content: LazyGridScope.(Int) -> Unit) {
    val inset = QuizzTvLayout.screenInset.dp
    BoxWithConstraints(modifier) {
        val columns = quizzCollectionColumns(maxWidth - inset * 2, 220.dp, LibraryGap).coerceAtMost(4)
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = inset, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(LibraryGap),
            verticalArrangement = Arrangement.spacedBy(LibraryGap),
        ) { content(columns) }
    }
}

private val LibraryGap = 20.dp

@Composable
private fun LibrarySkeletonGrid(modifier: Modifier) {
    QuizzTvSkeleton(stringResource(R.string.library_loading), modifier) {
        LibraryGrid(Modifier.fillMaxSize()) {
            items(6) { LibraryCardSkeleton() }
        }
    }
}
