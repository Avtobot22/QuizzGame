package com.quizzgame.feature.library.mobile.presentation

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
internal class MobileLibraryViewModel @Inject constructor(
    private val loadLibraryUseCase: LoadLibraryUseCase,
    private val restoreLibraryUseCase: RestoreLibraryUseCase,
    observeLibraryChangesUseCase: ObserveLibraryChangesUseCase,
) : BaseViewModel<MobileLibraryState, MobileLibraryIntent, Nothing>() {
    private var operation: Job? = null

    init {
        reload()
        viewModelScope.launch {
            observeLibraryChangesUseCase().collect {
                val content = state.value as? MobileLibraryState.Content
                if (content?.operation != MobileLibraryOperation.RESTORE) reload()
            }
        }
    }

    override fun createInitialState(): MobileLibraryState = MobileLibraryState.Loading

    override fun handleIntent(intent: MobileLibraryIntent) {
        when (intent) {
            MobileLibraryIntent.RELOAD -> reload()
            MobileLibraryIntent.LOAD_MORE -> loadMore()
            MobileLibraryIntent.RESTORE -> restore()
        }
    }

    private fun reload() {
        operation?.cancel()
        updateState { MobileLibraryState.Loading }
        operation = viewModelScope.launch { load() }
    }

    private fun loadMore() {
        val current = state.value as? MobileLibraryState.Content ?: return
        val cursor = current.nextCursor ?: return
        if (operation?.isActive == true) return
        updateState { current.copy(operation = MobileLibraryOperation.LOAD_MORE, problem = null, restored = false) }
        operation = viewModelScope.launch { load(cursor, current) }
    }

    private fun restore() {
        val current = state.value as? MobileLibraryState.Content ?: return
        if (operation?.isActive == true) return
        updateState { current.copy(operation = MobileLibraryOperation.RESTORE, problem = null, restored = false) }
        operation = viewModelScope.launch {
            val restoreResult = restoreLibraryUseCase()
            load(current = current, recovery = restoreResult)
        }
    }

    private suspend fun load(
        cursor: String? = null,
        current: MobileLibraryState.Content? = null,
        recovery: LibraryResult<Unit>? = null,
    ) {
        val recoveryFailure = (recovery as? LibraryResult.Failed)?.reason
        if (recoveryFailure == LibraryFailure.SignInRequired) {
            updateState { MobileLibraryState.SignInRequired }
            return
        }
        val result = loadLibraryUseCase(cursor)
        updateState {
            when (result) {
                is LibraryResult.Success -> MobileLibraryState.Content(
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
        current: MobileLibraryState.Content?,
        loadFailure: LibraryFailure,
    ): MobileLibraryState = when {
        loadFailure == LibraryFailure.SignInRequired ->
            MobileLibraryState.SignInRequired
        current == null -> MobileLibraryState.Failed(reason)
        else -> current.copy(operation = null, problem = reason, restored = false)
    }
}
