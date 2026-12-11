package com.quizzgame.shared.game.presentation

import androidx.lifecycle.viewModelScope
import com.quizzgame.core.presentation.BaseViewModel
import com.quizzgame.shared.game.domain.entity.AnswerInteraction
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.domain.usecase.ObserveGameUseCase
import com.quizzgame.shared.game.domain.usecase.PlayGameInForegroundUseCase
import com.quizzgame.shared.room.domain.entity.command.RoomCommand
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import kotlinx.coroutines.launch

abstract class GameViewModel(
    private val game: GameId,
    observeGameUseCase: ObserveGameUseCase,
    private val playGameInForegroundUseCase: PlayGameInForegroundUseCase,
    private val actions: GameActions,
) : BaseViewModel<GameUiState, GameIntent, Nothing>() {
    init {
        viewModelScope.launch {
            observeGameUseCase(game).collect { next ->
                updateState {
                    val same = it.question?.instanceId == next.snapshot?.question?.instanceId
                    it.copy(game = next, draft = it.draft.takeIf { same }.orEmpty())
                }
            }
        }
    }

    suspend fun whilePlaying() = playGameInForegroundUseCase(game)

    final override fun createInitialState() = GameUiState()

    final override fun handleIntent(intent: GameIntent) {
        when (intent) {
            is GameIntent.Select -> select(intent.optionId)
            is GameIntent.Command -> viewModelScope.launch { actions.command(game, intent.command) }
            GameIntent.Submit -> if (state.value.canSubmit) submit(state.value.draft) else Unit
            GameIntent.RetryAnswer -> viewModelScope.launch { actions.retryAnswerUseCase(game) }
            GameIntent.RetryConnection -> viewModelScope.launch { actions.reconnectGameUseCase() }
            GameIntent.Leave -> exit(RoomCommand.Leave)
            GameIntent.Close -> exit(RoomCommand.Close)
        }
    }

    private fun select(optionId: String) {
        val current = state.value
        val question = current.question ?: return
        if (!current.editable || question.options.none { it.id == optionId }) return
        when (val interaction = question.interaction) {
            AnswerInteraction.SingleChoice -> submit(listOf(optionId))
            is AnswerInteraction.MultiChoice -> updateState {
                val selected = it.draft
                val next = when {
                    optionId in selected -> selected - optionId
                    selected.size < interaction.maxSelections -> selected + optionId
                    else -> selected
                }
                it.copy(draft = next)
            }
        }
    }

    private fun submit(selection: List<String>) {
        viewModelScope.launch { actions.submitAnswerUseCase(game, selection) }
    }

    private fun exit(command: RoomCommand) {
        if (state.value.exiting) return
        updateState { it.copy(exiting = true, exitFailure = null) }
        viewModelScope.launch {
            val result = actions.sendRoomCommandUseCase(game.roomId, command)
            updateState {
                it.copy(
                    exiting = false,
                    exited = result is RoomResult.Success,
                    exitFailure = (result as? RoomResult.Failed)?.failure,
                )
            }
        }
    }
}
