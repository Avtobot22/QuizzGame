package com.quizzgame.shared.room.data.session

import com.quizzgame.shared.room.data.api.RoomGameRemoteDataSource
import com.quizzgame.shared.room.domain.repository.RoomGameKey
import com.quizzgame.shared.room.domain.repository.RoomGameOperation
import com.quizzgame.shared.room.domain.repository.RoomGameTransport
import kotlinx.serialization.json.JsonObject
import java.util.UUID
import javax.inject.Inject

internal class RoomGameTransportImpl @Inject constructor(
    private val coordinator: RoomSessionCoordinator,
    private val remote: RoomGameRemoteDataSource,
) : RoomGameTransport {
    override val current get() = coordinator.gameRoom

    override suspend fun whileForeground() = coordinator.foreground.run()

    override suspend fun reconnect() = coordinator.foreground.reconnect()

    override suspend fun request(
        key: RoomGameKey,
        operation: RoomGameOperation,
        commandId: UUID?,
        body: JsonObject?,
    ) = coordinator.gameAdmission.request(key, operation) { room ->
        remote.request(room, key.gameId, operation, commandId, body)
    }
}
