package com.quizzgame.shared.room.domain.usecase

import com.quizzgame.core.session.lifecycle.SessionState
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.room.domain.repository.RoomRepository
import javax.inject.Inject

class CreateRoomUseCase @Inject constructor(private val repository: RoomRepository) {
    suspend operator fun invoke(
        entryId: String,
        modeId: GameModeId = GameModeId.Friends,
        expectedOwner: SessionState.Ready? = null,
    ) = repository.create(entryId, modeId, expectedOwner)
}
