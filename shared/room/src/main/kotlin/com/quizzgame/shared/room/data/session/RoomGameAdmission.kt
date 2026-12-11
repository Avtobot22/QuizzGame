package com.quizzgame.shared.room.data.session

import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.core.session.lifecycle.SessionState
import com.quizzgame.shared.room.data.storage.StoredRoom
import com.quizzgame.shared.room.domain.entity.result.RoomFailure
import com.quizzgame.shared.room.domain.entity.result.RoomFailureReason
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.RoomRole
import com.quizzgame.shared.room.domain.entity.session.gameSessionId
import com.quizzgame.shared.room.domain.repository.RoomGameKey
import com.quizzgame.shared.room.domain.repository.RoomGameOperation
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonObject

internal class RoomGameAdmission(
    private val lock: Mutex,
    private val account: StateFlow<SessionState>,
    private val publication: RoomGamePublication,
    private val currentRoom: () -> ActiveRoom?,
    private val end: suspend (ActiveRoom, RoomFailureReason) -> Unit,
) {
    suspend fun request(
        key: RoomGameKey,
        operation: RoomGameOperation,
        call: suspend (StoredRoom) -> RoomResult<JsonObject>,
    ): RoomResult<JsonObject> {
        val room = lock.withLock { currentRoom()?.takeIf { admits(it, key, operation) } } ?: return interruptedGame()
        val result = call(room.saved)
        return lock.withLock {
            if (room !== currentRoom() || !admits(room, key, operation)) return@withLock interruptedGame()
            val reason = (result as? RoomResult.Failed)?.failure?.reason
            if (reason in MEMBERSHIP_REVOKED) end(room, requireNotNull(reason))
            result
        }
    }

    private fun admits(room: ActiveRoom, key: RoomGameKey, operation: RoomGameOperation): Boolean {
        val leaseMatches = room.saved.id == key.roomId && publication.epoch == key.epoch &&
            room.state.value.gameSessionId == key.gameId
        val available = room.connected || operation == RoomGameOperation.PRESENCE_EXIT
        val allowedRole = operation in PUBLIC_GAME_OPERATIONS || room.saved.credential.role == RoomRole.HOST
        return leaseMatches && available && allowedRole && room.isValid(account.value)
    }
}

private fun interruptedGame() = RoomResult.Failed(RoomFailure(AppFailure.OperationInterrupted, uncertain = true))
private val MEMBERSHIP_REVOKED = setOf(
    RoomFailureReason.INVALID_TOKEN,
    RoomFailureReason.EXPIRED,
    RoomFailureReason.REMOVED,
)
private val PUBLIC_GAME_OPERATIONS = setOf(RoomGameOperation.SNAPSHOT, RoomGameOperation.ANSWER)
