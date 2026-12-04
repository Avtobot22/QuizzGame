package com.quizzgame.shared.room.domain.repository

import com.quizzgame.core.session.lifecycle.SessionState
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.RoomSession

interface RoomRepository {
    suspend fun create(
        entryId: String,
        modeId: GameModeId = GameModeId.Friends,
        expectedOwner: SessionState.Ready? = null,
    ): RoomResult<RoomSession>
    suspend fun join(code: String, nickname: String, accountGeneration: Long?): RoomResult<RoomSession>
}
