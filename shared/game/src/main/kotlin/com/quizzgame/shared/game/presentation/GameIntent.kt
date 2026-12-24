package com.quizzgame.shared.game.presentation

import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GamePhaseKey

sealed interface GameIntent {
    data class Select(val phase: GamePhaseKey, val optionId: String) : GameIntent
    data class Command(val phase: GamePhaseKey, val command: GameCommand) : GameIntent
    data class Submit(val phase: GamePhaseKey) : GameIntent
    data class RetryAnswer(val phase: GamePhaseKey) : GameIntent
    data object RetryConnection : GameIntent
    data object Leave : GameIntent
    data object Close : GameIntent
}
