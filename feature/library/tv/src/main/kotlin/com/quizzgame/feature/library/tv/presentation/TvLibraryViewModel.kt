package com.quizzgame.feature.library.tv.presentation

import androidx.lifecycle.viewModelScope
import com.quizzgame.core.presentation.BaseViewModel
import com.quizzgame.shared.library.domain.entity.LibraryFailure
import com.quizzgame.shared.library.domain.entity.LibraryResult
import com.quizzgame.shared.library.domain.usecase.LoadLibraryUseCase
import com.quizzgame.shared.library.domain.usecase.ObserveLibraryChangesUseCase
import com.quizzgame.shared.library.domain.usecase.RestoreLibraryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class TvLibraryViewModel @Inject constructor(
    private val loadLibraryUseCase: LoadLibraryUseCase,
    private val restoreLibraryUseCase: RestoreLibraryUseCase,
    observeLibraryChangesUseCase: ObserveLibraryChangesUseCase,
) : BaseViewModel<TvLibraryState, TvLibraryIntent, Nothing>() {
    private var operation: Job? = null

    init {
        reload()
        viewModelScope.launch {
            observeLibraryChangesUseCase().collect {
                val content = state.value as? TvLibraryState.Content
                if (content?.operation != TvLibraryOperation.RESTORE) reload()
            }
        }
    }

    override fun createInitialState(): TvLibraryState = TvLibraryState.Loading

    override fun handleIntent(intent: TvLibraryIntent) {
        when (intent) {
            TvLibraryIntent.RELOAD -> refresh()
            TvLibraryIntent.LOAD_MORE -> loadMore()
            TvLibraryIntent.RESTORE -> restore()
        }
    }

    private fun reload() {
        operation?.cancel()
        updateState { TvLibraryState.Loading }
        operation = viewModelScope.launch { load() }
    }

    private fun refresh() {
        val current = state.value as? TvLibraryState.Content
        if (current == null) {
            reload()
            return
        }
        if (operation?.isActive == true) return
        updateState { current.copy(operation = TvLibraryOperation.REFRESH, problem = null, restored = false) }
        operation = viewModelScope.launch { load(current = current) }
    }

    private fun loadMore() {
        val current = state.value as? TvLibraryState.Content ?: return
        val cursor = current.nextCursor ?: return
        if (operation?.isActive == true) return
        updateState { current.copy(operation = TvLibraryOperation.LOAD_MORE, problem = null, restored = false) }
        operation = viewModelScope.launch { load(cursor, current) }
    }

    private fun restore() {
        val current = state.value as? TvLibraryState.Content ?: return
        if (operation?.isActive == true) return
        updateState { current.copy(operation = TvLibraryOperation.RESTORE, problem = null, restored = false) }
        operation = viewModelScope.launch {
            val restoreResult = restoreLibraryUseCase()
            load(current = current, recovery = restoreResult)
        }
    }

    private suspend fun load(
        cursor: String? = null,
        current: TvLibraryState.Content? = null,
        recovery: LibraryResult<Unit>? = null,
    ) {
        val recoveryFailure = (recovery as? LibraryResult.Failed)?.reason
        if (recoveryFailure == LibraryFailure.SignInRequired) {
            updateState { TvLibraryState.SignInRequired }
            return
        }
        val result = loadLibraryUseCase(cursor)
        updateState {
            when (result) {
                is LibraryResult.Success -> TvLibraryState.Content(
                    items = (current?.items.orEmpty().takeIf { cursor != null }.orEmpty() + result.value.items)
                        .distinctBy { it.id },
                    nextCursor = result.value.nextCursor.takeUnless { it == cursor },
                    problem = recoveryFailure,
                    restored = recovery is LibraryResult.Success,
                )
                is LibraryResult.Failed -> failed(recoveryFailure ?: result.reason, current, result.reason)
            }
        }
    }

    private fun failed(
        reason: LibraryFailure,
        current: TvLibraryState.Content?,
        loadFailure: LibraryFailure,
    ): TvLibraryState = when {
        loadFailure == LibraryFailure.SignInRequired ->
            TvLibraryState.SignInRequired
        current == null -> TvLibraryState.Failed(reason)
        else -> current.copy(operation = null, problem = reason, restored = false)
    }
}
