package com.quizzgame.shared.game.data.session

import com.quizzgame.shared.game.data.dto.GameSnapshotDto
import com.quizzgame.shared.game.data.mapper.toDomain
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.domain.entity.GameState
import com.quizzgame.shared.room.domain.entity.session.RoomRole
import com.quizzgame.shared.room.domain.entity.session.RoomSession
import com.quizzgame.shared.room.domain.repository.RoomGameKey
import kotlinx.serialization.json.Json
import java.time.Instant

internal class GameFixture {
    val json = Json { ignoreUnknownKeys = true }
    val dto = checkNotNull(javaClass.getResource("/game-open-player.json")).readText()
        .let { json.decodeFromString<GameSnapshotDto>(it) }
    val id = checkNotNull(GameId.parse(dto.roomId, dto.gameSessionId))
    val member = RoomSession(id.roomId, RoomRole.PARTICIPANT, Instant.parse("2026-12-10T10:00:00Z"), null)
    val key = RoomGameKey(id.roomId, id.sessionId, 1L)
    val projection = dto.toDomain(id, member, dto.gameVersion)
    val session = GameSession(id, member, key, GameState())
    val clock = GameClock()
    val anchor = checkNotNull(clock.anchor(null, projection.serverTime, 1_000L, 1_100L))
}
