package com.quizzgame.shared.game.domain.entity

import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.room.domain.entity.result.RoomFailure
import com.quizzgame.shared.room.domain.entity.session.RoomSession
import com.quizzgame.shared.room.domain.entity.snapshot.RoomEntry
import com.quizzgame.shared.room.domain.entity.snapshot.RoomGameSummary

sealed interface ActiveGameState {
    data object None : ActiveGameState
    data object Checking : ActiveGameState
    data class Reconnecting(val membership: RoomSession) : ActiveGameState
    data class Failed(val failure: RoomFailure) : ActiveGameState
    data class Lobby(val membership: RoomSession, val entry: RoomEntry) : ActiveGameState

    sealed interface Committed : ActiveGameState {
        val membership: RoomSession
        val game: GameId
        val entry: RoomEntry?
        val summary: RoomGameSummary?
        val modeId: GameModeId?
    }

    data class InGame(
        override val membership: RoomSession,
        override val game: GameId,
        override val entry: RoomEntry?,
        override val summary: RoomGameSummary?,
        override val modeId: GameModeId? = null,
    ) : Committed

    data class WaitingForHost(
        override val membership: RoomSession,
        override val game: GameId,
        override val entry: RoomEntry?,
        override val summary: RoomGameSummary,
        override val modeId: GameModeId? = null,
    ) : Committed

    data class Finished(
        override val membership: RoomSession,
        override val game: GameId,
        override val entry: RoomEntry?,
        override val summary: RoomGameSummary,
        override val modeId: GameModeId? = null,
    ) : Committed
}
