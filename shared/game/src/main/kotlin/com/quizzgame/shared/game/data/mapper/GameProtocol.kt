package com.quizzgame.shared.game.data.mapper

import com.quizzgame.shared.room.domain.entity.session.RoomId
import java.time.Instant
import java.time.format.DateTimeParseException
import java.util.UUID

internal const val GAME_PROTOCOL = 1
internal const val MAX_PLAYERS = 128
internal const val MAX_QUESTIONS = 1_000

internal class UnsupportedGameProtocol : IllegalArgumentException("Unsupported game protocol")

internal fun gameUuid(value: String): UUID = requireNotNull(RoomId.parse(value)).value

internal fun gameInstant(value: String): Instant = try {
    require(value.endsWith('Z'))
    Instant.parse(value).also { require(it.epochSecond in 0..MAX_TIME_SECONDS) }
} catch (_: DateTimeParseException) {
    invalidGame()
}

internal fun String.bounded(max: Int): String = also {
    require(isNotBlank() && codePointCount(0, length) <= max)
}

internal fun invalidGame(): Nothing = throw IllegalArgumentException("Invalid game protocol data")

private const val MAX_TIME_SECONDS = 4_102_444_800L
