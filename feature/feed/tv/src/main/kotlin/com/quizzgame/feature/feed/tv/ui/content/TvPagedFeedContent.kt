package com.quizzgame.feature.feed.tv.ui.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.quizzgame.core.error.operation.OperationKind
import com.quizzgame.core.ui.tokens.QuizzTvLayout
import com.quizzgame.feature.feed.tv.presentation.TvFeedIntent
import com.quizzgame.feature.feed.tv.presentation.TvFeedState
import com.quizzgame.feature.feed.tv.ui.card.featuredGame
import com.quizzgame.feature.feed.tv.ui.paging.TvFeedRefreshAction
import com.quizzgame.feature.feed.tv.ui.rail.TvPagedRail
import com.quizzgame.feature.feed.tv.ui.status.TvFeedAppendingSections
import com.quizzgame.feature.feed.tv.ui.status.TvFeedPageError
import com.quizzgame.feature.feed.tv.ui.tags.TvFeedTags
import com.quizzgame.shared.catalog.domain.entity.QuizCard
import com.quizzgame.shared.feed.domain.entity.section.QuizRail
import kotlinx.coroutines.flow.Flow

@Composable
internal fun TvPagedFeedContent(
    sections: LazyPagingItems<QuizRail>,
    onIntent: (TvFeedIntent) -> Unit,
    items: (QuizRail) -> Flow<PagingData<QuizCard>>,
    state: TvFeedState,
    focus: TvFeedFocus,
    modifier: Modifier,
    onSignIn: () -> Unit,
) {
    LazyColumn(
        state = focus.list,
        modifier = modifier.fillMaxSize().testTag(TvFeedTags.CONTENT)
            .focusRequester(focus.viewport).focusRestorer(focus.firstRail),
        contentPadding = PaddingValues(top = 8.dp, bottom = QuizzTvLayout.verticalInset.dp),
        verticalArrangement = Arrangement.spacedBy(QuizzTvLayout.sectionGap.dp),
    ) {
        feedRails(sections, items, state, focus, onIntent, onSignIn)
        feedLoadStates(sections, onSignIn) { onIntent(TvFeedIntent.Retry) }
    }
}

private fun LazyListScope.feedRails(
    sections: LazyPagingItems<QuizRail>,
    items: (QuizRail) -> Flow<PagingData<QuizCard>>,
    state: TvFeedState,
    focus: TvFeedFocus,
    onIntent: (TvFeedIntent) -> Unit,
    onSignIn: () -> Unit,
) {
    items(sections.itemCount, key = sections.itemKey { it.id }) { index ->
        sections[index]?.let { rail ->
            val leading = index == 0
            TvPagedRail(
                rail, items, state, focus.firstRailAt(index),
                headerAction = if (leading) {
                    {
                        TvFeedRefreshAction(sections.loadState.refresh is LoadState.Loading) {
                            onIntent(TvFeedIntent.Refresh)
                        }
                    }
                } else {
                    null
                },
                onOpen = { card ->
                    focus.saveBeforeOpening(rail.id, card.id)
                    onIntent(TvFeedIntent.Open(card.entryId))
                },
                onSignIn = onSignIn,
                restoreCardId = focus.cardToRestore(rail, index),
                restoreRevision = focus.restoreRevision,
                onFocused = { cardId -> focus.record(rail.id, cardId) },
                featured = if (leading) rail.cards.featuredGame() else null,
            )
        }
    }
}

private fun LazyListScope.feedLoadStates(
    sections: LazyPagingItems<QuizRail>,
    onSignIn: () -> Unit,
    onRetry: () -> Unit,
) {
    val refresh = sections.loadState.refresh as? LoadState.Error
    if (refresh != null) {
        item(key = "refresh-error") {
            TvFeedPageError(
                refresh.error,
                true,
                onRetry,
                onSignIn,
                operation = OperationKind.USER_REFRESH,
                tag = TvFeedTags.REFRESH_RETRY,
            )
        }
    }
    when (val append = sections.loadState.append) {
        is LoadState.Loading -> item(key = "sections-loading") { TvFeedAppendingSections() }
        is LoadState.Error -> item(key = "sections-error") {
            TvFeedPageError(append.error, true, onRetry, onSignIn, tag = TvFeedTags.APPEND_RETRY)
        }
        is LoadState.NotLoading -> Unit
    }
}
