package com.quizzgame.shared.game.domain.usecase

import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.domain.repository.GameRepository
import javax.inject.Inject

class AdvanceGameUseCase @Inject constructor(private val repository: GameRepository) {
    suspend operator fun invoke(game: GameId) = repository.command(game, GameCommand.ADVANCE)
}
