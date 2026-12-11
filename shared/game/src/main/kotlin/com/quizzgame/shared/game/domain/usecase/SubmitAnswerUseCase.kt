package com.quizzgame.shared.game.domain.usecase

import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.domain.repository.GameRepository
import javax.inject.Inject

class SubmitAnswerUseCase @Inject constructor(private val repository: GameRepository) {
    suspend operator fun invoke(game: GameId, selection: List<String>) = repository.submit(game, selection)
}
