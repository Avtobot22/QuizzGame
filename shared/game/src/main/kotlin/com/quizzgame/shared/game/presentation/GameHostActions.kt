package com.quizzgame.shared.game.presentation

import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.domain.usecase.AbortGameUseCase
import com.quizzgame.shared.game.domain.usecase.AdvanceGameUseCase
import com.quizzgame.shared.game.domain.usecase.ReportMediaReadyUseCase
import com.quizzgame.shared.game.domain.usecase.ResumeGameUseCase
import javax.inject.Inject

class GameHostActions @Inject constructor(
    private val advanceGameUseCase: AdvanceGameUseCase,
    private val resumeGameUseCase: ResumeGameUseCase,
    private val reportMediaReadyUseCase: ReportMediaReadyUseCase,
    private val abortGameUseCase: AbortGameUseCase,
) {
    suspend fun send(game: GameId, command: GameCommand) = when (command) {
        GameCommand.ADVANCE -> advanceGameUseCase(game)
        GameCommand.RESUME -> resumeGameUseCase(game)
        GameCommand.MEDIA_READY -> reportMediaReadyUseCase(game)
        GameCommand.ABORT -> abortGameUseCase(game)
    }
}
