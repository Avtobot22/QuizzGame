package com.quizzgame.shared.room.data

import com.quizzgame.core.coroutines.DispatcherProvider
import com.quizzgame.core.network.auth.CredentialsProvider
import com.quizzgame.core.network.auth.CredentialsSnapshot
import com.quizzgame.shared.room.data.api.RoomGameRemoteDataSource
import com.quizzgame.shared.room.data.storage.RoomCredential
import com.quizzgame.shared.room.data.storage.StoredRoom
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.RoomId
import com.quizzgame.shared.room.domain.entity.session.RoomRole
import com.quizzgame.shared.room.domain.repository.RoomGameOperation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.util.UUID

class RoomGameHttpContractTest {
    @Test
    fun oneServerRestoresEachPhoneReceiptAndKeepsHostProjectionPublic() = runBlocking {
        val signedIn = CredentialsProvider { CredentialsSnapshot("fixture-account", sessionGeneration = 7) }
        RoomHttpFixture(signedIn).use { http ->
            val server = GameRoomServer()
            http.dispatchWith(server)
            val host = storedRoom(RoomRole.HOST, "host")
            val first = storedRoom(RoomRole.PARTICIPANT, "phone-a")
            val second = storedRoom(RoomRole.PARTICIPANT, "phone-b")
            val client = RoomGameRemoteDataSource(http.executor, http.json, IO)
            val keyA = UUID.randomUUID()
            val keyB = UUID.randomUUID()
            val a = async { client.request(first, GAME_ID, RoomGameOperation.ANSWER, keyA, ANSWER_A) }
            val b = async { client.request(second, GAME_ID, RoomGameOperation.ANSWER, keyB, ANSWER_B) }
            assertTrue(a.await() is RoomResult.Success)
            assertTrue(b.await() is RoomResult.Success)
            assertTrue(client.request(first, GAME_ID, RoomGameOperation.ANSWER, keyA, ANSWER_A) is RoomResult.Success)
            val duplicate = client.request(first, GAME_ID, RoomGameOperation.ANSWER, UUID.randomUUID(), ANSWER_B)
            assertEquals(33002, (duplicate as RoomResult.Failed).failure.reasonCode)

            val restored = RoomGameRemoteDataSource(http.executor, http.json, IO)
            val public = restored.request(host, GAME_ID, RoomGameOperation.SNAPSHOT, null, null) as RoomResult.Success
            val firstProjection = restored.request(
                first,
                GAME_ID,
                RoomGameOperation.SNAPSHOT,
                null,
                null,
            ) as RoomResult.Success
            val secondProjection = restored.request(
                second,
                GAME_ID,
                RoomGameOperation.SNAPSHOT,
                null,
                null,
            ) as RoomResult.Success
            assertEquals(JsonPrimitive(2), public.value["answeredCount"])
            assertNull(public.value["self"])
            assertEquals(JsonPrimitive(keyA.toString()), firstProjection.value["self"])
            assertEquals(JsonPrimitive(keyB.toString()), secondProjection.value["self"])
            assertEquals(2, server.answerCount())
        }
    }

    @Test
    fun gameGoneDoesNotExpireRoomCredential() = runBlocking {
        RoomHttpFixture().use { http ->
            val client = RoomGameRemoteDataSource(http.executor, http.json, IO)
            http.reply(410, """{"reasonCode":33005,"debugMessage":"fixture"}""")
            val member = storedRoom(RoomRole.PARTICIPANT, "phone-a")
            val result = client.request(member, GAME_ID, RoomGameOperation.ANSWER, UUID.randomUUID(), ANSWER_A)
            val failure = (result as RoomResult.Failed).failure
            assertNull(failure.reason)
            assertEquals(33005, failure.reasonCode)
            assertEquals(member.credential.token, http.request().getHeader("X-Room-Token"))
        }
    }

    private fun storedRoom(role: RoomRole, token: String) =
        StoredRoom(ROOM_ID, RoomCredential(role, token, Instant.now().plusSeconds(600)), null, null)

    private class GameRoomServer : Dispatcher() {
        private val answers = mutableMapOf<String, Pair<String, String>>()

        @Synchronized
        override fun dispatch(request: RecordedRequest): MockResponse {
            if (request.getHeader("Authorization") != null) return MockResponse().setResponseCode(403)
            val token = request.getHeader("X-Room-Token") ?: return MockResponse().setResponseCode(401)
            return when (request.path) {
                "/api/rooms/$ROOM_ID/games/$GAME_ID" -> snapshot(token)
                "/api/rooms/$ROOM_ID/games/$GAME_ID/answers" -> answer(token, request)
                else -> MockResponse().setResponseCode(404)
            }
        }

        @Synchronized
        fun answerCount() = answers.size

        private fun snapshot(token: String): MockResponse {
            val answer = answers[token]?.first
            val own = if (answer == null) "" else ""","self":"$answer""""
            return MockResponse().setBody("""{"answeredCount":${answers.size}$own}""")
        }

        private fun answer(token: String, request: RecordedRequest): MockResponse {
            if (token == "host") return MockResponse().setResponseCode(403)
            val key = checkNotNull(request.getHeader("Idempotency-Key"))
            val attempt = key to request.body.readUtf8()
            val accepted = answers.putIfAbsent(token, attempt)
            if (accepted != null && accepted != attempt) {
                return MockResponse().setResponseCode(409).setBody("""{"reasonCode":33002,"debugMessage":"fixture"}""")
            }
            return MockResponse().setBody("""{"commandId":"$key","status":"accepted"}""")
        }
    }

    private companion object {
        val ROOM_ID = RoomId(UUID(0, 1))
        val GAME_ID = UUID(0, 2)
        val ANSWER_A = JsonObject(mapOf("optionId" to JsonPrimitive("a")))
        val ANSWER_B = JsonObject(mapOf("optionId" to JsonPrimitive("b")))
        val IO = object : DispatcherProvider {
            override val default = Dispatchers.Default
            override val io = Dispatchers.IO
        }
    }
}
