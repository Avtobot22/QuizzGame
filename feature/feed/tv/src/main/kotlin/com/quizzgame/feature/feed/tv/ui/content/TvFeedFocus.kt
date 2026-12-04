package com.quizzgame.feature.feed.tv.ui.content

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.feature.feed.tv.presentation.TvFeedPosition
import com.quizzgame.shared.feed.domain.entity.section.QuizRail

@Composable
internal fun rememberTvFeedFocus(
    sections: LazyPagingItems<QuizRail>,
    initialPosition: TvFeedPosition?,
    active: Boolean,
    onPositionChange: (TvFeedPosition) -> Unit,
): TvFeedFocus {
    val list = rememberLazyListState()
    val activeState = rememberUpdatedState(active)
    val callback = rememberUpdatedState(onPositionChange)
    val focus = remember(list) { TvFeedFocus(list, initialPosition, activeState) { callback.value(it) } }
    val position = focus.position
    val restoreIndex = sections.itemSnapshotList.items.indexOfFirst { it.id == position?.railId }
    val append = sections.loadState.append
    val canLoad = append.hasPendingPages()
    LaunchedEffect(active, restoreIndex, position, sections.itemCount, append) {
        if (!active || position == null) return@LaunchedEffect
        if (restoreIndex >= 0) {
            focus.revealRail(restoreIndex)
        } else if (canLoad && sections.itemCount > 0) {
            sections[sections.itemCount - 1]
        } else if (!canLoad) {
            focus.releaseSavedTarget()
        }
    }
    TvEntryFocus(focus.viewport, active && (position == null || restoreIndex < 0 && !canLoad))
    return focus
}

private fun LoadState.hasPendingPages(): Boolean = when (this) {
    LoadState.Loading -> true
    is LoadState.NotLoading -> !endOfPaginationReached
    is LoadState.Error -> false
}

internal class TvFeedFocus(
    val list: LazyListState,
    initialPosition: TvFeedPosition?,
    private val active: State<Boolean>,
    private val onPositionChange: (TvFeedPosition) -> Unit,
) {
    val viewport = FocusRequester()
    val firstRail = FocusRequester()
    var position by mutableStateOf(initialPosition)
        private set
    var restoreRevision by mutableIntStateOf(0)
        private set
    private var restoringSavedCard by mutableStateOf(position != null)

    suspend fun revealRail(index: Int) {
        if (list.layoutInfo.visibleItemsInfo.none { it.index == index }) list.scrollToItem(index)
    }

    fun releaseSavedTarget() {
        restoringSavedCard = false
    }

    fun saveBeforeOpening(railId: String, cardId: String) {
        rememberPosition(TvFeedPosition(railId, cardId))
        restoringSavedCard = true
        viewport.saveFocusedChild()
    }

    fun firstRailAt(index: Int): FocusRequester? = firstRail.takeIf { index == list.firstVisibleItemIndex }

    fun cardToRestore(rail: QuizRail, index: Int): String? {
        val target = position
        return when {
            !active.value -> null
            target == null && index == list.firstVisibleItemIndex -> rail.cards.firstOrNull()?.id
            target?.railId == rail.id -> target.cardId
            else -> null
        }
    }

    fun record(railId: String, cardId: String) {
        val target = TvFeedPosition(railId, cardId)
        if (restoringSavedCard && target != position) {
            // Автоматический фокус после перехода может прийти позже первого запроса.
            restoreRevision++
            return
        }
        restoringSavedCard = false
        rememberPosition(target)
    }

    private fun rememberPosition(target: TvFeedPosition) {
        if (target == position) return
        position = target
        onPositionChange(target)
    }
}
