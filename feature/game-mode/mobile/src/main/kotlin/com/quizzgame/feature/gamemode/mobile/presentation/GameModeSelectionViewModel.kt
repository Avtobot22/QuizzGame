package com.quizzgame.feature.gamemode.mobile.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.quizzgame.core.presentation.BaseViewModel
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.commerce.domain.scenario.CommerceInvalidation
import com.quizzgame.shared.quizentry.domain.entity.QuizEntryResult
import com.quizzgame.shared.quizentry.domain.usecase.LoadQuizEntryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class GameModeSelectionViewModel @Inject constructor(
    private val loadQuizEntryUseCase: LoadQuizEntryUseCase,
    private val saved: SavedStateHandle,
    invalidation: CommerceInvalidation,
) : BaseViewModel<GameModeSelectionState, GameModeSelectionIntent, Nothing>() {
    private var entryId: String? = saved["entryId"]
    private var loading: Job? = null

    init {
        reload()
        viewModelScope.launch { invalidation.revision.drop(1).collect { reload(keepContent = true) } }
    }

    override fun createInitialState() = GameModeSelectionState(
        selection = saved.get<String>("modeSelection")?.let(GameModeId::parse),
    )

    override fun handleIntent(intent: GameModeSelectionIntent) {
        when (intent) {
            is GameModeSelectionIntent.Load -> {
                if (state.value.selection == null) intent.initial?.let(::select)
                if (entryId == null) {
                    entryId = intent.entryId
                    saved["entryId"] = intent.entryId
                    reload()
                }
            }
            is GameModeSelectionIntent.Select -> select(intent.mode)
            GameModeSelectionIntent.Retry -> reload()
        }
    }

    private fun select(mode: GameModeId) {
        saved["modeSelection"] = mode.value
        updateState { it.copy(selection = mode) }
    }

    private fun reload(keepContent: Boolean = false) {
        val id = entryId ?: return
        loading?.cancel()
        if (!keepContent) updateState { it.copy(result = null) }
        loading = viewModelScope.launch {
            val result = loadQuizEntryUseCase(id)
            val content = (result as? QuizEntryResult.Loaded)?.content
            updateState {
                val mode = it.selection?.takeIf { id -> content?.modes?.any { mode -> mode.id == id } != false }
                it.copy(result = result, selection = mode)
            }
        }
    }
}
