package com.quizzgame.shared.room.data.mapper

import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.room.data.dto.admission.CredentialDto
import com.quizzgame.shared.room.data.dto.snapshot.ActiveGameDto
import com.quizzgame.shared.room.data.dto.snapshot.InviteDto
import com.quizzgame.shared.room.data.dto.snapshot.ParticipantDto
import com.quizzgame.shared.room.data.dto.snapshot.SnapshotDto
import com.quizzgame.shared.room.data.storage.RoomCredential
import com.quizzgame.shared.room.domain.entity.admission.RoomJoinInput
import com.quizzgame.shared.room.domain.entity.admission.RoomJoinLink
import com.quizzgame.shared.room.domain.entity.session.ParticipantId
import com.quizzgame.shared.room.domain.entity.session.RoomId
import com.quizzgame.shared.room.domain.entity.session.RoomRole
import com.quizzgame.shared.room.domain.entity.session.roomUuid
import com.quizzgame.shared.room.domain.entity.snapshot.RoomCapacity
import com.quizzgame.shared.room.domain.entity.snapshot.RoomConnection
import com.quizzgame.shared.room.domain.entity.snapshot.RoomEntry
import com.quizzgame.shared.room.domain.entity.snapshot.RoomGameStatus
import com.quizzgame.shared.room.domain.entity.snapshot.RoomGameSummary
import com.quizzgame.shared.room.domain.entity.snapshot.RoomInvite
import com.quizzgame.shared.room.domain.entity.snapshot.RoomParticipant
import com.quizzgame.shared.room.domain.entity.snapshot.RoomPermissions
import com.quizzgame.shared.room.domain.entity.snapshot.RoomPhase
import com.quizzgame.shared.room.domain.entity.snapshot.RoomPolicy
import com.quizzgame.shared.room.domain.entity.snapshot.RoomSnapshot
import java.time.Instant
import java.time.format.DateTimeParseException
import java.util.UUID

internal fun SnapshotDto.toDomain(role: RoomRole, links: RoomJoinLink): RoomSnapshot {
    val room = requireNotNull(RoomId.parse(roomId))
    val phase = when (state) {
        "lobby" -> RoomPhase.LOBBY
        "starting" -> RoomPhase.STARTING
        "inGame" -> RoomPhase.IN_GAME
        "closed" -> RoomPhase.CLOSED
        else -> invalidRoomData()
    }
    val game = gameReference(phase)
    require(players.size <= MAX_ROOM_PLAYERS)
    val roster = players.map(ParticipantDto::toDomain)
    require(version >= 0 && capacity.minPlayers in 0..capacity.maxPlayers && capacity.maxPlayers in 1..MAX_ROOM_PLAYERS)
    require(roster.size <= capacity.maxPlayers && roster.distinctBy { it.id }.size == roster.size)
    require(entry.title.isNotBlank())
    val actions = permissions.run { RoomPermissions(canStart, canClose, canKick, canReady) }
    require(actions.validFor(role))
    require(role == RoomRole.HOST || join == null)
    return RoomSnapshot(
        roomId = room,
        entry = RoomEntry(requireNotNull(entry.entryId.roomUuid()), entry.title),
        phase = phase,
        version = version,
        capacity = RoomCapacity(capacity.minPlayers, capacity.maxPlayers),
        policy = RoomPolicy(policy.guestPlayersAllowed, policy.allPlayersReadyRequired),
        players = roster,
        permissions = actions,
        expiresAt = roomInstant(expiresAt),
        join = join?.toDomain(links),
        modeId = modeId?.let(::GameModeId),
        gameSessionId = game,
        activeGame = activeGame?.toDomain(role, modeId),
    )
}

private fun SnapshotDto.gameReference(phase: RoomPhase): UUID? {
    val game = gameSessionId?.let { requireNotNull(it.roomUuid()) }
    when (phase) {
        RoomPhase.IN_GAME -> require(game != null)
        RoomPhase.LOBBY, RoomPhase.STARTING -> require(game == null)
        RoomPhase.CLOSED -> Unit
    }
    require(activeGame == null || phase == RoomPhase.IN_GAME)
    return game
}

private fun ActiveGameDto.toDomain(role: RoomRole, modeId: String?): RoomGameSummary {
    val gameStatus = when (status) {
        "running"        -> RoomGameStatus.RUNNING
        "waitingForHost" -> RoomGameStatus.WAITING_FOR_HOST
        "finished"       -> RoomGameStatus.FINISHED
        "aborted"        -> RoomGameStatus.ABORTED
        else             -> invalidRoomData()
    }
    validateLimits()
    require(gameStatus != RoomGameStatus.WAITING_FOR_HOST || reconnectDeadline != null)
    selfSummary?.let {
        require(role == RoomRole.PARTICIPANT || modeId == GameModeId.Turbo.value)
        require(it.score >= 0 && (it.rank == null || it.rank > 0))
    }
    return RoomGameSummary(
        gameStatus,
        title,
        questionIndex,
        questionCount,
        playerCount,
        reconnectDeadline?.let(::roomInstant),
        selfSummary?.score,
        selfSummary?.rank,
    )
}

private fun ActiveGameDto.validateLimits() {
    require(title.isNotBlank() && title.length <= MAX_GAME_TITLE_LENGTH)
    require(playerCount in 0..MAX_ROOM_PLAYERS)
    require(questionCount == null || questionCount > 0)
    if (questionIndex != null) require(questionIndex in 1..requireNotNull(questionCount))
}

private const val MAX_ROOM_PLAYERS = 128
private const val MAX_GAME_TITLE_LENGTH = 200

private fun RoomPermissions.validFor(role: RoomRole): Boolean = when (role) {
    RoomRole.HOST -> !canReady
    RoomRole.PARTICIPANT -> !canStart && !canClose && !canKick
}

private fun InviteDto.toDomain(links: RoomJoinLink): RoomInvite {
    require(RoomJoinInput.validCode(code))
    return RoomInvite(code, url.takeIf { links.codeFrom(it) == code }, roomInstant(expiresAt))
}

internal fun ParticipantDto.toDomain(): RoomParticipant = RoomParticipant(
    id = ParticipantId(requireNotNull(participantId.roomUuid())),
    displayName = requireNotNull(RoomJoinInput.nickname(displayName)),
    ready = ready,
    connection = when (connection) {
        "connected" -> RoomConnection.CONNECTED
        "reconnecting" -> RoomConnection.RECONNECTING
        "disconnected" -> RoomConnection.DISCONNECTED
        else -> invalidRoomData()
    },
)

internal fun CredentialDto.toDomain(): RoomCredential {
    val roomRole = when (role) {
        "host" -> RoomRole.HOST
        "participant" -> RoomRole.PARTICIPANT
        else -> invalidRoomData()
    }
    require(roomToken.isNotEmpty() && roomToken.all { it in '!'..'~' } && !RoomJoinInput.validCode(roomToken))
    return RoomCredential(roomRole, roomToken, roomInstant(expiresAt))
}

internal fun roomInstant(value: String): Instant = try {
    Instant.parse(value)
} catch (_: DateTimeParseException) {
    invalidRoomData()
}

internal fun invalidRoomData(): Nothing = throw IllegalArgumentException("Invalid room protocol data")
