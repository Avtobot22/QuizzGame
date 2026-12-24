package com.quizzgame.shared.game.domain.usecase

import com.quizzgame.shared.game.domain.entity.GamePhaseKey
import com.quizzgame.shared.game.domain.repository.GameRepository
import javax.inject.Inject

class RetryAnswerUseCase @Inject constructor(private val repository: GameRepository) {
    suspend operator fun invoke(phase: GamePhaseKey) = repository.retryAnswer(phase)
}
