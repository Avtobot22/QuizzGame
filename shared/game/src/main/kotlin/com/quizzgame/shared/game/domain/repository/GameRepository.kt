package com.quizzgame.shared.game.domain.repository

import com.quizzgame.shared.game.domain.entity.ActiveGameState
import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.domain.entity.GameState
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import kotlinx.coroutines.flow.Flow

interface GameRepository {

    fun observe(game: GameId): Flow<GameState>
    fun observeActive(): Flow<ActiveGameState>
    suspend fun whilePlaying(game: GameId)
    suspend fun submit(game: GameId, selection: List<String>)
    suspend fun retryAnswer(game: GameId)
    suspend fun command(game: GameId, command: GameCommand)
    suspend fun abortActive(game: GameId): RoomResult<Unit>
    suspend fun reconnect()
}
