package com.quizzgame.shared.game.presentation

import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GamePhaseKey
import com.quizzgame.shared.game.domain.usecase.ReconnectGameUseCase
import com.quizzgame.shared.game.domain.usecase.RetryAnswerUseCase
import com.quizzgame.shared.game.domain.usecase.SubmitAnswerUseCase
import com.quizzgame.shared.room.domain.usecase.SendRoomCommandUseCase
import javax.inject.Inject

class GameActions @Inject constructor(
    val submitAnswerUseCase: SubmitAnswerUseCase,
    val retryAnswerUseCase: RetryAnswerUseCase,
    val reconnectGameUseCase: ReconnectGameUseCase,
    val sendRoomCommandUseCase: SendRoomCommandUseCase,
    private val host: GameHostActions,
) {
    suspend fun command(phase: GamePhaseKey, command: GameCommand) = host.send(phase, command)
}
