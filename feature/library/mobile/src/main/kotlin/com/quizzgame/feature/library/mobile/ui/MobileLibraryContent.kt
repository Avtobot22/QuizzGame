package com.quizzgame.feature.library.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzButton
import com.quizzgame.core.designsystem.mobile.QuizzButtonStyle
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.designsystem.mobile.QuizzNoticeAction
import com.quizzgame.core.designsystem.mobile.QuizzNoticeBanner
import com.quizzgame.core.designsystem.mobile.QuizzScreenScaffold
import com.quizzgame.core.designsystem.mobile.QuizzTopBar
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.status.QuizzNoticeTone
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.feature.library.mobile.R
import com.quizzgame.feature.library.mobile.presentation.MobileLibraryIntent
import com.quizzgame.feature.library.mobile.presentation.MobileLibraryOperation
import com.quizzgame.feature.library.mobile.presentation.MobileLibraryState
import com.quizzgame.feature.library.mobile.ui.tags.MobileLibraryTags
import com.quizzgame.shared.library.presentation.LibraryFilter
import com.quizzgame.shared.library.presentation.collection
import com.quizzgame.shared.library.presentation.hasPurchaseAndRental

@Composable
internal fun MobileLibraryContent(
    state: MobileLibraryState,
    onIntent: (MobileLibraryIntent) -> Unit,
    onSignIn: () -> Unit,
    onEntry: (String) -> Unit,
    onCatalog: () -> Unit = {},
) {
    val title = stringResource(R.string.library_title)
    val gridModifier = Modifier
    QuizzScreenScaffold(topBar = {
        QuizzTopBar(title) {
            if (state is MobileLibraryState.Content) LibraryRestore(state.operation, onIntent)
        }
    }) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).testTag(MobileLibraryTags.ROOT),
            contentAlignment = Alignment.Center,
        ) {
            val grid = gridModifier.widthIn(max = QuizzMobileLayout.contentWidth).fillMaxSize()
            when (state) {
                MobileLibraryState.Loading -> LibrarySkeletonGrid(grid)
                MobileLibraryState.SignInRequired -> Box(
                    Modifier.verticalScroll(rememberScrollState()),
                ) { LibrarySignIn(onSignIn) }
                is MobileLibraryState.Failed -> LibraryLoadFailure(state.reason) {
                    onIntent(MobileLibraryIntent.RELOAD)
                }
                is MobileLibraryState.Content -> LibraryCollection(
                    state,
                    onIntent,
                    onEntry = onEntry,
                    onCatalog = onCatalog,
                    modifier = grid,
                )
            }
        }
    }
}

@Composable
private fun LibraryCollection(
    state: MobileLibraryState.Content,
    onIntent: (MobileLibraryIntent) -> Unit,
    onEntry: (String) -> Unit,
    onCatalog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var filter by rememberSaveable { mutableStateOf(LibraryFilter.ALL) }
    val canFilter = state.nextCursor != null || remember(state.items) { state.items.hasPurchaseAndRental() }
    val selected = filter.takeIf { canFilter } ?: LibraryFilter.ALL
    val games = remember(state.items, selected) { state.items.collection(selected) }
    val hasFeedback = state.problem != null || state.restored
    val showCenteredEmpty = games.isEmpty() && state.nextCursor == null && !canFilter && !hasFeedback
    if (showCenteredEmpty) {
        Box(modifier.padding(horizontal = QuizzMobileLayout.pageGutter), contentAlignment = Alignment.Center) {
            Box(Modifier.verticalScroll(rememberScrollState())) { LibraryEmpty(onCatalog) }
        }
        return
    }
    LibraryGrid(modifier) { columns ->
        if (canFilter) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                LibraryFilters(selected) { filter = it }
            }
        }
        libraryMessages(state) { onIntent(MobileLibraryIntent.RELOAD) }
        if (games.isEmpty() && state.nextCursor == null) {
            item(span = { GridItemSpan(maxLineSpan) }) { LibraryEmpty(onCatalog) }
        }
        val loading = state.operation == MobileLibraryOperation.LOAD_MORE
        libraryGameRows(games, columns, loading, onEntry)
        if (!loading && state.nextCursor != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                QuizzButton(
                    { onIntent(MobileLibraryIntent.LOAD_MORE) },
                    enabled = state.operation == null,
                    style = QuizzButtonStyle.TONAL,
                ) { Text(stringResource(R.string.library_more)) }
            }
        }
    }
}

private fun LazyGridScope.libraryMessages(state: MobileLibraryState.Content, retry: () -> Unit) {
    val problem = state.problem
    if (problem == null && !state.restored) return
    item(key = "library-feedback", span = { GridItemSpan(maxLineSpan) }) {
        if (problem != null) {
            QuizzNoticeBanner(
                tone = QuizzNoticeTone.ERROR,
                icon = QuizzStatusIcon.GENERIC,
                actions = {
                    QuizzNoticeAction(
                        stringResource(R.string.library_reload),
                        QuizzStatusIcon.SYNC,
                        retry,
                        enabled = state.operation == null,
                    )
                },
            ) { Text(libraryProblemMessage(problem), style = MaterialTheme.typography.bodyMedium) }
        } else {
            QuizzIconLabel(
                QuizzStatusIcon.CHECK.resource,
                Modifier.padding(vertical = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
                iconSize = 16.dp,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            ) { Text(stringResource(R.string.library_restored), style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

@Composable
private fun LibraryFilters(current: LibraryFilter, onSelect: (LibraryFilter) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LibraryFilter.entries.forEach { value ->
            FilterChip(
                selected = current == value,
                onClick = { onSelect(value) },
                label = { Text(stringResource(value.label())) },
            )
        }
    }
}

private fun LibraryFilter.label(): Int = when (this) {
    LibraryFilter.ALL -> R.string.library_all
    LibraryFilter.OWNED -> R.string.library_purchased
    LibraryFilter.RENTED -> R.string.library_rented
}

@Composable
private fun LibraryRestore(operation: MobileLibraryOperation?, onIntent: (MobileLibraryIntent) -> Unit) {
    val label = if (operation == MobileLibraryOperation.RESTORE) {
        R.string.library_restoring
    } else {
        R.string.library_restore_short
    }
    QuizzButton(
        { onIntent(MobileLibraryIntent.RESTORE) },
        Modifier.testTag(MobileLibraryTags.RESTORE),
        style = QuizzButtonStyle.TEXT,
        enabled = operation == null,
    ) {
        if (operation == MobileLibraryOperation.RESTORE) {
            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
        } else {
            Text(stringResource(label))
        }
    }
}
