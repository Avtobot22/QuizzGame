package com.quizzgame.shared.game.domain.usecase

import com.quizzgame.shared.game.domain.repository.GameRepository
import javax.inject.Inject

class ObserveActiveGameUseCase @Inject constructor(private val repository: GameRepository) {
    operator fun invoke() = repository.observeActive()
}
