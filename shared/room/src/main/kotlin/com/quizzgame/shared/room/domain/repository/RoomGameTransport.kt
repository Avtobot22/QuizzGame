package com.quizzgame.shared.room.domain.repository

import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.RoomId
import com.quizzgame.shared.room.domain.entity.session.RoomSession
import com.quizzgame.shared.room.domain.entity.session.RoomStreamState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.JsonObject
import java.util.UUID

interface RoomGameTransport {

    val current: StateFlow<RoomResult<RoomGameRoom?>?>
    suspend fun whileForeground()
    suspend fun reconnect()
    suspend fun request(
        key: RoomGameKey,
        operation: RoomGameOperation,
        commandId: UUID? = null,
        body: JsonObject? = null,
    ): RoomResult<JsonObject>
}

data class RoomGameKey(val roomId: RoomId, val gameId: UUID, val epoch: Long)

data class RoomGameRoom(
    val session: RoomSession,
    val stream: RoomStreamState,
    val epoch: Long,
    val frame: RoomGameFrame?,
    val live: Boolean,
)

class RoomGameFrame(val version: Long, val payload: JsonObject, val conflict: Boolean = false)

enum class RoomGameOperation {
    SNAPSHOT,
    ANSWER,
    COMMAND,
    PRESENCE,
    PRESENCE_EXIT,
}
