package com.quizzgame.feature.feed.tv.ui.rail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.quizzgame.feature.feed.tv.presentation.TvFeedState
import com.quizzgame.shared.catalog.domain.entity.QuizCard
import com.quizzgame.shared.feed.domain.entity.section.QuizRail
import kotlinx.coroutines.flow.Flow

@Composable
internal fun TvPagedRail(
    rail: QuizRail,
    items: (QuizRail) -> Flow<PagingData<QuizCard>>,
    state: TvFeedState,
    entryFocus: FocusRequester?,
    headerAction: (@Composable () -> Unit)?,
    onOpen: (QuizCard) -> Unit,
    onSignIn: () -> Unit,
    restoreCardId: String? = null,
    restoreRevision: Int = 0,
    onFocused: (String) -> Unit = {},
    featured: QuizCard? = null,
) {
    val flow = remember(items, rail.id, rail.snapshotId) { items(rail) }
    val cards = flow.collectAsLazyPagingItems()
    TvRailImagePrefetch(cards, state.prefetch)
    TvQuizRail(
        rail, onOpen, state.parallax,
        entryFocus = entryFocus,
        headerAction = headerAction,
        pagingItems = cards,
        onSignIn = onSignIn,
        restoreCardId = restoreCardId,
        restoreRevision = restoreRevision,
        onFocused = onFocused,
        featured = featured,
    )
}
