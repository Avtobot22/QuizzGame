package com.quizzgame.feature.feed.tv.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.quizzgame.core.error.operation.OperationKind
import com.quizzgame.core.navigation.effect.NavigationResultEffect
import com.quizzgame.feature.feed.tv.presentation.TvFeedIntent
import com.quizzgame.feature.feed.tv.presentation.TvFeedViewModel
import com.quizzgame.feature.feed.tv.ui.content.TvPagedFeedContent
import com.quizzgame.feature.feed.tv.ui.content.rememberTvFeedFocus
import com.quizzgame.feature.feed.tv.ui.paging.TvFeedPagingEffects
import com.quizzgame.feature.feed.tv.ui.status.TvFeedEmpty
import com.quizzgame.feature.feed.tv.ui.status.TvFeedLoading
import com.quizzgame.feature.feed.tv.ui.status.TvFeedPageError

@Composable
fun TvFeedScreen(
    onOpenEntry: (String) -> Boolean,
    requestFocus: Boolean,
    modifier: Modifier = Modifier,
    onSignIn: () -> Unit = {
    },
) {
    val viewModel: TvFeedViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val sections = viewModel.feed.collectAsLazyPagingItems()
    val hasContent = sections.itemCount > 0
    val focus = rememberTvFeedFocus(sections, state.position, requestFocus && hasContent) {
        viewModel.onIntent(TvFeedIntent.RememberPosition(it))
    }
    TvFeedPagingEffects(viewModel.events, sections)
    NavigationResultEffect(state.destination, { viewModel.onIntent(TvFeedIntent.NavigationHandled) }, onOpenEntry)
    val refresh = sections.loadState.refresh
    Box(modifier.fillMaxSize()) {
        when {
            hasContent -> TvPagedFeedContent(
                sections,
                viewModel::onIntent,
                viewModel::items,
                state,
                focus,
                Modifier,
                onSignIn,
            )
            refresh is LoadState.Error -> TvFeedPageError(
                refresh.error,
                false,
                { viewModel.onIntent(TvFeedIntent.Retry) },
                onSignIn,
                operation = OperationKind.INITIAL_LOAD,
            )
            refresh is LoadState.Loading -> TvFeedLoading()
            else -> TvFeedEmpty({ viewModel.onIntent(TvFeedIntent.Refresh) }, requestFocus)
        }
    }
}
