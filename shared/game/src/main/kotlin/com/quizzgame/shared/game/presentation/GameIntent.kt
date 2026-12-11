package com.quizzgame.shared.game.presentation

import com.quizzgame.shared.game.domain.entity.GameCommand

sealed interface GameIntent {
    data class Select(val optionId: String) : GameIntent
    data class Command(val command: GameCommand) : GameIntent
    data object Submit : GameIntent
    data object RetryAnswer : GameIntent
    data object RetryConnection : GameIntent
    data object Leave : GameIntent
    data object Close : GameIntent
}
