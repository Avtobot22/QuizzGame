package com.quizzgame.shared.room.data.api

import com.quizzgame.core.coroutines.DispatcherProvider
import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.core.network.api.ApiCallExecutor
import com.quizzgame.core.network.auth.RequestPolicy
import com.quizzgame.shared.room.data.mapper.mapRoom
import com.quizzgame.shared.room.data.storage.StoredRoom
import com.quizzgame.shared.room.domain.entity.result.RoomFailure
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.repository.RoomGameOperation
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import okhttp3.ResponseBody
import java.io.IOException
import java.util.UUID
import javax.inject.Inject

internal class RoomGameRemoteDataSource @Inject constructor(
    private val executor: ApiCallExecutor,
    private val json: Json,
    private val dispatchers: DispatcherProvider,
) {
    suspend fun request(
        room: StoredRoom,
        gameId: UUID,
        operation: RoomGameOperation,
        commandId: UUID?,
        payload: JsonObject?,
    ): RoomResult<JsonObject> = try {
        withContext(dispatchers.io) {
            executor.call(RoomGameApi::class.java) {
                val id = room.id.toString()
                val game = gameId.toString()
                val token = room.credential.token
                val policy = RequestPolicy()
                if (operation == RoomGameOperation.SNAPSHOT) {
                    game(id, game, token, policy)
                } else {
                    command(
                        id,
                        game,
                        operation.path(),
                        token,
                        requireNotNull(commandId).toString(),
                        requireNotNull(payload),
                        policy,
                    )
                }
            }.mapRoom(gameOperation = true) { body ->
                json.parseToJsonElement(body.readGamePayload()).jsonObject
            }
        }
    } catch (_: IOException) {
        RoomResult.Failed(RoomFailure(AppFailure.OperationInterrupted, uncertain = true))
    }
}

private fun ResponseBody.readGamePayload(): String = use {
    require(contentLength() <= MAX_GAME_PAYLOAD_BYTES)
    val source = source()
    require(!source.request(MAX_GAME_PAYLOAD_BYTES + 1))
    source.readUtf8()
}

private fun RoomGameOperation.path(): String = when (this) {
    RoomGameOperation.SNAPSHOT -> error("Expected a game mutation")
    RoomGameOperation.ANSWER -> "answers"
    RoomGameOperation.COMMAND -> "commands"
    RoomGameOperation.PRESENCE, RoomGameOperation.PRESENCE_EXIT -> "presence"
}

private const val MAX_GAME_PAYLOAD_BYTES = 256L * 1024
