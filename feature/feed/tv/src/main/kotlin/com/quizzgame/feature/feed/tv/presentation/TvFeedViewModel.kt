package com.quizzgame.feature.feed.tv.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.map
import com.quizzgame.core.flags.AppFeatureFlags
import com.quizzgame.core.presentation.BaseViewModel
import com.quizzgame.shared.commerce.domain.scenario.CommerceInvalidation
import com.quizzgame.shared.feed.domain.entity.section.QuizRail
import com.quizzgame.shared.feed.domain.usecase.LoadFeedUseCase
import com.quizzgame.shared.feed.domain.usecase.LoadRailItemsUseCase
import com.quizzgame.shared.feed.presentation.FeedRailCache
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class TvFeedViewModel @Inject constructor(
    loadFeedUseCase: LoadFeedUseCase,
    loadRailItemsUseCase: LoadRailItemsUseCase,
    private val flags: AppFeatureFlags,
    private val savedStateHandle: SavedStateHandle,
    invalidation: CommerceInvalidation = CommerceInvalidation(),
) : BaseViewModel<TvFeedState, TvFeedIntent, TvFeedEvent>() {
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val feed = invalidation.revision.flatMapLatest { loadFeedUseCase() }.map { pages ->
        pages.filter { it is QuizRail }.map { it as QuizRail }
    }.cachedIn(viewModelScope)
    private val rails = FeedRailCache(viewModelScope, loadRailItemsUseCase::invoke)

    override fun createInitialState() = TvFeedState(
        prefetch = flags.catalogPrefetch(),
        parallax = flags.catalogParallax(),
        position = savedStateHandle.get<ArrayList<String>>(PositionKey)?.takeIf { it.size == 2 }
            ?.let { TvFeedPosition(it[0], it[1]) },
    )

    fun items(rail: QuizRail) = rails.items(rail)

    override fun handleIntent(intent: TvFeedIntent) {
        when (intent) {
            TvFeedIntent.Retry -> viewModelScope.launch { emitEvent(TvFeedEvent.RETRY) }
            TvFeedIntent.Refresh -> viewModelScope.launch { emitEvent(TvFeedEvent.REFRESH) }
            is TvFeedIntent.Open -> updateState {
                if (it.destination == null && intent.entryId.isNotBlank()) it.copy(destination = intent.entryId) else it
            }
            is TvFeedIntent.RememberPosition -> {
                val position = intent.position
                savedStateHandle[PositionKey] = arrayListOf(position.railId, position.cardId)
                updateState { it.copy(position = position) }
            }
            TvFeedIntent.NavigationHandled -> updateState { it.copy(destination = null) }
        }
    }
}

private const val PositionKey = "catalog_position"
