package com.quizzgame.shared.game.domain.usecase

import com.quizzgame.shared.game.domain.repository.GameRepository
import javax.inject.Inject

class ReconnectGameUseCase @Inject constructor(private val repository: GameRepository) {
    suspend operator fun invoke() = repository.reconnect()
}
