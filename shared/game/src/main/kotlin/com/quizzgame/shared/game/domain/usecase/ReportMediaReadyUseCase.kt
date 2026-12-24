package com.quizzgame.shared.game.domain.usecase

import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GamePhaseKey
import com.quizzgame.shared.game.domain.repository.GameRepository
import javax.inject.Inject

class ReportMediaReadyUseCase @Inject constructor(private val repository: GameRepository) {
    suspend operator fun invoke(phase: GamePhaseKey) = repository.command(phase, GameCommand.MEDIA_READY)
}
