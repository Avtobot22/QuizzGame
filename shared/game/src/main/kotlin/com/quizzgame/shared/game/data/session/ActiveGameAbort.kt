package com.quizzgame.shared.game.data.session

import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.shared.game.data.dto.GameSnapshotDto
import com.quizzgame.shared.game.data.mapper.toDomain
import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.room.domain.entity.result.RoomFailure
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.RoomRole
import com.quizzgame.shared.room.domain.repository.RoomGameKey
import com.quizzgame.shared.room.domain.repository.RoomGameOperation
import com.quizzgame.shared.room.domain.repository.RoomGameRoom
import com.quizzgame.shared.room.domain.repository.RoomGameTransport
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import javax.inject.Inject

internal class ActiveGameAbort @Inject constructor(private val transport: RoomGameTransport, private val json: Json) {
    private val mutex = Mutex()
    private var retry: Pair<GameId, HostCommandAttempt>? = null

    suspend fun abort(id: GameId): RoomResult<Unit> = mutex.withLock {
        val member = (transport.current.value as? RoomResult.Success<RoomGameRoom?>)?.value
        if (member?.session?.role != RoomRole.HOST) return@withLock interrupted()
        val key = RoomGameKey(id.roomId, id.sessionId, member.epoch)
        val result = transport.request(key, RoomGameOperation.SNAPSHOT)
        if (result is RoomResult.Failed) return@withLock result
        val payload = (result as RoomResult.Success).value
        val snapshot = try {
            json.decodeFromJsonElement<GameSnapshotDto>(payload).toDomain(id, member.session, null).snapshot
        } catch (_: IllegalArgumentException) {
            return@withLock invalidResponse()
        }
        if (snapshot.phase.terminal) return@withLock RoomResult.Success(Unit)
        if (!snapshot.permissions.canAbort) return@withLock interrupted()
        val attempt = retry?.takeIf { it.first == id && it.second.phaseId == snapshot.phaseId }?.second
            ?: hostCommand(snapshot, GameCommand.ABORT, null)
        val response = transport.request(key, RoomGameOperation.COMMAND, attempt.commandId, attempt.body)
        val ack = when (response) {
            is RoomResult.Failed -> response
            is RoomResult.Success -> if (response.value.matchesCommand(json, attempt)) {
                RoomResult.Success(Unit)
            } else {
                invalidResponse()
            }
        }
        retry = (id to attempt).takeIf { ack is RoomResult.Failed && ack.failure.uncertain }
        ack
    }

    private fun interrupted() = RoomResult.Failed(RoomFailure(AppFailure.OperationInterrupted))

    private fun invalidResponse() = RoomResult.Failed(RoomFailure(AppFailure.InvalidServerData, uncertain = true))
}
