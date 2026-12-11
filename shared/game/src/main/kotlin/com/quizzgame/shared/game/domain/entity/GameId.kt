package com.quizzgame.shared.game.domain.entity

import com.quizzgame.shared.room.domain.entity.session.RoomId
import java.util.UUID

data class GameId(val roomId: RoomId, val sessionId: UUID) {
    companion object {
        fun parse(roomId: String, sessionId: String): GameId? {
            val room = RoomId.parse(roomId) ?: return null
            val game = RoomId.parse(sessionId) ?: return null
            return GameId(room, game.value)
        }
    }
}
