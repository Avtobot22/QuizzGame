package com.quizzgame.shared.game.data.session

import com.quizzgame.shared.game.data.dto.PresenceAckDto
import com.quizzgame.shared.game.data.mapper.gameInstant
import com.quizzgame.shared.game.data.mapper.gameUuid
import com.quizzgame.shared.game.domain.entity.GameConnectionState
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.RoomRole
import com.quizzgame.shared.room.domain.repository.RoomGameKey
import com.quizzgame.shared.room.domain.repository.RoomGameOperation
import com.quizzgame.shared.room.domain.repository.RoomGameTransport
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.put
import java.util.UUID
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

internal class GamePresence @Inject constructor(private val transport: RoomGameTransport, private val json: Json) {
    suspend fun maintain(key: RoomGameKey, update: suspend (UUID?) -> Unit) {
        var sequence = 0L
        val enter = send(key, "enter", null, sequence) ?: return
        val lease = enter.leaseId
        var delayMillis = enter.heartbeatMillis
        try {
            update(lease)
            while (true) {
                delay(delayMillis.milliseconds)
                val heartbeat = send(key, "heartbeat", lease, ++sequence)
                if (heartbeat?.leaseId != lease) return
                delayMillis = heartbeat.heartbeatMillis
            }
        } finally {
            withContext(NonCancellable) {
                update(null)
                withTimeoutOrNull(EXIT_TIMEOUT_MS.milliseconds) { send(key, "exit", lease, ++sequence) }
            }
        }
    }

    private suspend fun send(key: RoomGameKey, kind: String, lease: UUID?, sequence: Long): PresenceReceipt? {
        val body = buildJsonObject {
            put("kind", kind)
            if (lease != null) put("presenceLeaseId", lease.toString())
            put("sequence", sequence)
        }
        val operation = if (kind == "exit") RoomGameOperation.PRESENCE_EXIT else RoomGameOperation.PRESENCE
        val result = transport.request(key, operation, UUID.randomUUID(), body)
        val value = (result as? RoomResult.Success)?.value ?: return null
        return try {
            val ack = json.decodeFromJsonElement<PresenceAckDto>(value)
            val ttl = gameInstant(ack.expiresAt).toEpochMilli() - gameInstant(ack.serverTime).toEpochMilli()
            require(ttl > 0)
            PresenceReceipt(
                gameUuid(ack.presenceLeaseId),
                (ttl / HEARTBEATS_PER_TTL).coerceIn(MIN_HEARTBEAT_MS, MAX_HEARTBEAT_MS),
            )
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}

private class PresenceReceipt(val leaseId: UUID, val heartbeatMillis: Long)

private const val MIN_HEARTBEAT_MS = 250L
private const val MAX_HEARTBEAT_MS = 5_000L
private const val EXIT_TIMEOUT_MS = 1_000L

private const val HEARTBEATS_PER_TTL = 3

internal fun GameSession.presenceKey(game: GameId): RoomGameKey? = liveKey.takeIf {
    id == game && room.role == RoomRole.HOST && state.connection == GameConnectionState.LIVE &&
        state.snapshot?.phase?.terminal == false
}
