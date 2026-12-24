package com.quizzgame.shared.game.domain.usecase

import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.domain.repository.GameRepository
import javax.inject.Inject

class ObserveGameUseCase @Inject constructor(private val repository: GameRepository) {
    operator fun invoke(game: GameId) = repository.observe(game)
}
