package com.quizzgame.shared.game.data.session

import com.quizzgame.shared.game.data.dto.GameSnapshotDto
import com.quizzgame.shared.game.data.mapper.GameProjection
import com.quizzgame.shared.game.data.mapper.UnsupportedGameProtocol
import com.quizzgame.shared.game.data.mapper.toDomain
import com.quizzgame.shared.game.domain.entity.GameConnectionState
import com.quizzgame.shared.game.domain.entity.GameFailure
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.repository.RoomGameFrame
import com.quizzgame.shared.room.domain.repository.RoomGameKey
import com.quizzgame.shared.room.domain.repository.RoomGameOperation
import com.quizzgame.shared.room.domain.repository.RoomGameTransport
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlin.time.Duration.Companion.milliseconds

internal class GameProjectionSync(
    private val transport: RoomGameTransport,
    private val clock: GameClock,
    private val json: Json,
    private val lock: Mutex,
    private val session: MutableStateFlow<GameSession?>,
) {
    fun acceptFrame(live: GameSession, frame: RoomGameFrame): GameSession {
        val current = live.copy(frame = frame)
        return try {
            current.apply(decode(frame.payload, current, frame.version))
        } catch (_: UnsupportedGameProtocol) {
            current.unsupported()
        } catch (_: IllegalArgumentException) {
            current.invalidProjection()
        }
    }

    suspend fun sync(key: RoomGameKey) {
        do {
            val sampled = refresh(key)
            val active = lock.withLock { session.value?.takeIf { it.liveKey == key } }
            if (active == null || active.state.snapshot?.phase?.terminal == true && sampled) return
            delay((if (sampled) CLOCK_REFRESH_MS else SNAPSHOT_RETRY_MS).milliseconds)
        } while (true)
    }

    suspend fun refresh(key: RoomGameKey): Boolean {
        val start = clock.now()
        val result = transport.request(key, RoomGameOperation.SNAPSHOT)
        val received = clock.now()
        return lock.withLock {
            val current = session.value?.takeIf { it.liveKey == key } ?: return@withLock false
            if (result is RoomResult.Failed) {
                session.value = current.copy(
                    state = current.state.copy(
                        connection = GameConnectionState.RECONNECTING,
                        failure = GameFailure.Transport(result.failure),
                    ),
                )
                return@withLock false
            }
            val payload = (result as RoomResult.Success).value
            try {
                val projection = decode(payload, current, null)
                val anchor = clock.anchor(current.state.anchor, projection.serverTime, start, received)
                val updated = current.apply(projection, anchor)
                session.value = updated
                updated.state.connection == GameConnectionState.LIVE
            } catch (_: UnsupportedGameProtocol) {
                session.value = current.unsupported()
                false
            } catch (_: IllegalArgumentException) {
                session.value = current.invalidProjection()
                false
            }
        }
    }

    private fun decode(payload: JsonObject, current: GameSession, version: Long?): GameProjection =
        json.decodeFromJsonElement<GameSnapshotDto>(payload).toDomain(current.id, current.room, version)
}

private const val CLOCK_REFRESH_MS = 30_000L
private const val SNAPSHOT_RETRY_MS = 3_000L
