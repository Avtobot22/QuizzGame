package com.quizzgame.shared.game.data.mapper

import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.game.data.dto.GamePermissionsDto
import com.quizzgame.shared.game.data.dto.GameSnapshotDto
import com.quizzgame.shared.game.data.dto.HostPresenceDto
import com.quizzgame.shared.game.data.dto.HostWaitDto
import com.quizzgame.shared.game.domain.entity.AnswerInteraction
import com.quizzgame.shared.game.domain.entity.AnswerProgress
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.domain.entity.GamePermissions
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import com.quizzgame.shared.game.domain.entity.GameTiming
import com.quizzgame.shared.game.domain.entity.HostCheckpoint
import com.quizzgame.shared.game.domain.entity.HostPresence
import com.quizzgame.shared.game.domain.entity.HostWait
import com.quizzgame.shared.game.domain.entity.InputTopology
import com.quizzgame.shared.game.domain.entity.QuestionContent
import com.quizzgame.shared.room.domain.entity.session.RoomRole
import com.quizzgame.shared.room.domain.entity.session.RoomSession

internal fun GameSnapshotDto.toDomain(id: GameId, room: RoomSession, envelopeVersion: Long?): GameProjection {
    if (protocolVersion != GAME_PROTOCOL) throw UnsupportedGameProtocol()
    require(GameId.parse(roomId, gameSessionId) == id && room.roomId == id.roomId)
    require(gameVersion >= 0 && (envelopeVersion == null || gameVersion == envelopeVersion))
    val stage = phase.toGamePhase()
    val mode = GameModeId(modeId)
    val ruleset = rules.toDomain(mode)
    val content = question?.toDomain()
    val host = room.role == RoomRole.HOST
    val privateAllowed = if (host) {
        ruleset.inputTopology == InputTopology.TV_REMOTE
    } else {
        ruleset.inputTopology == InputTopology.PHONES
    }
    validateSchema(stage, host, privateAllowed)
    validateIdentity(room, ruleset.inputTopology, content)
    if (permissions.canAnswer) require(self != null && privateAllowed)
    val wait = waitingForHost?.toDomain()
    val presence = hostPresence?.toDomain()
    if (wait != null && presence?.present == false) require(wait.reconnectDeadline == presence.reconnectDeadline)
    return GameProjection(
        GameSnapshot(
            id, gameVersion, mode, ruleset, stage, gameUuid(phaseId), timing(stage), content,
            answerProgress?.let {
                require(it.eligibleCount in 0..MAX_PLAYERS && it.answeredCount in 0..it.eligibleCount)
                AnswerProgress(it.answeredCount, it.eligibleCount)
            },
            permissions.toDomain(), self?.toDomain(content, stage), reveal?.toDomain(requireNotNull(content)),
            leaderboard?.toStandings(), result?.toDomain(stage),
            presence, wait,
        ).also { it.validatePlayerResult() },
        gameInstant(serverTime),
    )
}

private fun GameSnapshotDto.validateSchema(stage: GamePhase, host: Boolean, privateAllowed: Boolean) {
    require((question != null) == (stage in QUESTION_PHASES))
    require((reveal != null) == (stage == GamePhase.REVEAL))
    require((leaderboard != null) == (stage == GamePhase.LEADERBOARD || stage == GamePhase.ROUND_SUMMARY))
    require((result != null) == stage.terminal)
    require((waitingForHost != null) == (stage == GamePhase.WAITING_FOR_HOST))
    require(privateAllowed || self == null && result?.self == null)
    require(answerProgress == null || stage in QUESTION_PHASES)
    validatePermissions(stage, host)
}

private fun GameSnapshotDto.validateIdentity(room: RoomSession, topology: InputTopology, content: QuestionContent?) {
    if (topology == InputTopology.TV_REMOTE) {
        require(room.role == RoomRole.HOST && self != null)
        if (content != null) {
            require(content.interaction == AnswerInteraction.SingleChoice && content.options.size <= MAX_REMOTE_OPTIONS)
        }
    }
    if (self?.participantId != null) require(self.participantId == room.self?.toString())
}

private fun GameSnapshotDto.validatePermissions(stage: GamePhase, host: Boolean) {
    require(!permissions.canAnswer || stage == GamePhase.QUESTION_OPEN)
    require(!permissions.canAdvance || stage in ADVANCE_PHASES && rules.pacing == "hostAdvance")
    require(!permissions.canResume || stage == GamePhase.WAITING_FOR_HOST && hostPresence?.status == "present")
    require(!permissions.canReportMediaReady || stage == GamePhase.PREPARING && question != null)
    require(!permissions.canAbort || !stage.terminal)
    val hostControls = permissions.canAdvance || permissions.canAbort || permissions.canResume ||
        permissions.canReportMediaReady
    require(host || !hostControls)
}

private fun GameSnapshotDto.timing(stage: GamePhase): GameTiming {
    val open = openedAt?.let(::gameInstant)
    val deadline = deadlineAt?.let(::gameInstant)
    val end = phaseEndsAt?.let(::gameInstant)
    val advance = advanceAvailableAt?.let(::gameInstant)
    require((open == null) == (deadline == null))
    if (open != null && deadline != null) require(deadline > open)
    if (stage == GamePhase.COUNTDOWN) require(open != null && end == open)
    if (stage == GamePhase.QUESTION_OPEN) require(open != null)
    if (stage.terminal) require(open == null && end == null && advance == null)
    return GameTiming(open, deadline, end, advance)
}

private fun GamePermissionsDto.toDomain() = GamePermissions(
    canAnswer,
    canAdvance,
    canAbort,
    canReportMediaReady,
    canResume,
)

private fun HostPresenceDto.toDomain(): HostPresence {
    val deadline = reconnectDeadline?.let(::gameInstant)
    return when (status) {
        "present" -> HostPresence(true, deadline)
        "absent"  -> HostPresence(false, requireNotNull(deadline))
        else      -> invalidGame()
    }
}

private fun HostWaitDto.toDomain() = HostWait(
    gameInstant(reconnectDeadline),
    when (checkpoint) {
        "preparing"    -> HostCheckpoint.PREPARING
        "leaderboard"  -> HostCheckpoint.LEADERBOARD
        "roundSummary" -> HostCheckpoint.ROUND_SUMMARY
        else           -> invalidGame()
    },
)

private fun String.toGamePhase(): GamePhase = when (this) {
    "preparing"      -> GamePhase.PREPARING
    "countdown"      -> GamePhase.COUNTDOWN
    "questionOpen"   -> GamePhase.QUESTION_OPEN
    "questionClosed" -> GamePhase.QUESTION_CLOSED
    "reveal"         -> GamePhase.REVEAL
    "leaderboard"    -> GamePhase.LEADERBOARD
    "roundSummary"   -> GamePhase.ROUND_SUMMARY
    "waitingForHost" -> GamePhase.WAITING_FOR_HOST
    "finished"       -> GamePhase.FINISHED
    "aborted"        -> GamePhase.ABORTED
    else             -> throw UnsupportedGameProtocol()
}

private val QUESTION_PHASES = setOf(
    GamePhase.PREPARING,
    GamePhase.COUNTDOWN,
    GamePhase.QUESTION_OPEN,
    GamePhase.QUESTION_CLOSED,
    GamePhase.REVEAL,
)
private val ADVANCE_PHASES = setOf(GamePhase.REVEAL, GamePhase.LEADERBOARD, GamePhase.ROUND_SUMMARY)

private const val MAX_REMOTE_OPTIONS = 4
