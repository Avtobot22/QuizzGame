package com.quizzgame.shared.room.data.api

import com.quizzgame.core.network.auth.RequestPolicy
import kotlinx.serialization.json.JsonObject
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Streaming
import retrofit2.http.Tag

internal interface RoomGameApi {
    @Streaming
    @Headers("Cache-Control: no-store")
    @GET("$GAME_API")
    suspend fun game(
        @Path("roomId") roomId: String,
        @Path("gameId") gameId: String,
        @Header(ROOM_AUTH_HEADER) token: String,
        @Tag policy: RequestPolicy,
    ): ResponseBody

    @Streaming
    @POST("$GAME_API/{operation}")
    suspend fun command(
        @Path("roomId") roomId: String,
        @Path("gameId") gameId: String,
        @Path("operation") operation: String,
        @Header(ROOM_AUTH_HEADER) token: String,
        @Header(ROOM_ATTEMPT_HEADER) key: String,
        @Body body: JsonObject,
        @Tag policy: RequestPolicy,
    ): ResponseBody
}

private const val GAME_API = "$ROOM_API/{roomId}/games/{gameId}"
