package com.quizzgame.shared.game.data.session

import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.shared.game.data.dto.AnswerAckDto
import com.quizzgame.shared.game.data.dto.GameCommandAckDto
import com.quizzgame.shared.game.data.mapper.GameProjection
import com.quizzgame.shared.game.data.mapper.gameInstant
import com.quizzgame.shared.game.data.mapper.gameUuid
import com.quizzgame.shared.game.domain.entity.AnswerSubmissionState
import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GameConnectionState
import com.quizzgame.shared.game.domain.entity.GameFailure
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import com.quizzgame.shared.game.domain.entity.GameState
import com.quizzgame.shared.game.domain.entity.GameTimeAnchor
import com.quizzgame.shared.game.domain.entity.OwnAnswer
import com.quizzgame.shared.room.domain.entity.result.RoomFailure
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.RoomSession
import com.quizzgame.shared.room.domain.repository.RoomGameFrame
import com.quizzgame.shared.room.domain.repository.RoomGameKey
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import java.util.UUID

internal data class GameSession(
    val id: GameId,
    val room: RoomSession,
    val key: RoomGameKey,
    val state: GameState,
    val liveKey: RoomGameKey? = null,
    val frame: RoomGameFrame? = null,
    val presenceLease: UUID? = null,
    val answerAttempt: AnswerAttempt? = null,
    val hostAttempt: HostCommandAttempt? = null,
    private val lastPlayedIndex: Int = 0,
) {

    fun forConnection(next: RoomGameKey): GameSession =
        if (key == next) this else disconnected().copy(key = next, frame = null)

    fun disconnected(): GameSession = copy(
        liveKey = null,
        presenceLease = null,
        state = state.copy(
            anchor = null,
            connection = GameConnectionState.RECONNECTING,
            submission = when (val current = state.submission) {
                is AnswerSubmissionState.Sending -> AnswerSubmissionState.Unknown(current.selection)
                else                             -> current
            },
            commandPending = false,
            presenceReady = false,
        ),
    )

    fun unsupported(): GameSession = copy(
        state = state.copy(
            connection = GameConnectionState.INCOMPATIBLE,
            failure = GameFailure.UnsupportedProtocol,
        ),
    )

    fun invalidProjection(): GameSession = copy(
        state = state.copy(
            connection = GameConnectionState.RECONNECTING,
            failure = GameFailure.InvalidProjection,
        ),
    )

    fun apply(projection: GameProjection, anchor: GameTimeAnchor? = state.anchor): GameSession {
        val next = projection.snapshot
        return when (reduceGame(state.snapshot, next)) {
            ProjectionDecision.CONFLICT                       -> invalidProjection()
            ProjectionDecision.STALE                          -> syncClockIfConnecting(anchor)
            ProjectionDecision.APPLY, ProjectionDecision.SAME -> applySnapshot(next, anchor)
        }
    }

    private fun syncClockIfConnecting(anchor: GameTimeAnchor?): GameSession {
        if (state.connection != GameConnectionState.CONNECTING || anchor == null) return this
        return copy(state = state.copy(connection = GameConnectionState.LIVE, anchor = anchor))
    }

    private fun replaysQuestion(index: Int?): Boolean =
        state.snapshot?.question == null && index != null && index <= lastPlayedIndex

    private fun applySnapshot(next: GameSnapshot, anchor: GameTimeAnchor?): GameSession {
        val index = next.question?.index
        if (replaysQuestion(index)) return invalidProjection()
        val accepted = next.self?.answer as? OwnAnswer.Accepted
        val sameInstance = next.question != null && state.snapshot?.question?.instanceId == next.question.instanceId
        val stillOpen = next.phase == GamePhase.QUESTION_OPEN && sameInstance
        val submission = when {
            accepted != null -> AnswerSubmissionState.Accepted(accepted.selection, accepted.commandId)
            stillOpen        -> state.submission
            else             -> AnswerSubmissionState.Idle
        }
        val answer = answerAttempt.takeIf { stillOpen && accepted == null }
        val host = hostAttempt?.takeIf { it.phaseId == next.phaseId }
        return copy(
            state = state.copy(
                snapshot = next,
                anchor = anchor,
                connection = if (anchor != null) GameConnectionState.LIVE else GameConnectionState.CONNECTING,
                submission = submission,
                commandPending = host != null && state.commandPending,
                failure = state.failure.takeIf {
                    submission is AnswerSubmissionState.Unknown || host != null && !state.commandPending
                },
            ),
            lastPlayedIndex = when (next.phase) {
                GamePhase.QUESTION_OPEN, GamePhase.QUESTION_CLOSED, GamePhase.REVEAL -> requireNotNull(index)
                else -> lastPlayedIndex
            },
            answerAttempt = answer,
            hostAttempt = host,
        )
    }

    fun applyAnswer(result: RoomResult<JsonObject>, json: Json): GameSession {
        val attempt = requireNotNull(answerAttempt)
        val failure = when (result) {
            is RoomResult.Failed  -> result.failure
            is RoomResult.Success -> if (result.value.matchesAnswer(json, attempt, requireNotNull(state.snapshot))) {
                null
            } else {
                invalidAck()
            }
        }
        val uncertain = failure?.uncertain == true || failure?.reasonCode == ALREADY_ANSWERED
        return copy(
            answerAttempt = attempt.takeIf { failure != null && uncertain },
            state = state.copy(
                submission = when {
                    failure == null -> AnswerSubmissionState.Accepted(attempt.selection, attempt.commandId)
                    uncertain       -> AnswerSubmissionState.Unknown(attempt.selection)
                    else            -> AnswerSubmissionState.Idle
                },
                failure = failure?.let(GameFailure::Transport),
            ),
        )
    }

    fun applyHostCommand(result: RoomResult<JsonObject>, json: Json): GameSession {
        val attempt = requireNotNull(hostAttempt)
        val failure = when (result) {
            is RoomResult.Failed  -> result.failure
            is RoomResult.Success -> if (result.value.matchesCommand(json, attempt)) null else invalidAck()
        }
        return copy(
            hostAttempt = attempt.takeIf {
                failure?.uncertain == true || failure == null && attempt.kind != GameCommand.MEDIA_READY
            },
            state = state.copy(
                commandPending = failure == null && attempt.kind != GameCommand.MEDIA_READY,
                failure = failure?.let(GameFailure::Transport),
            ),
        )
    }
}

private fun JsonObject.matchesAnswer(json: Json, attempt: AnswerAttempt, snapshot: GameSnapshot): Boolean =
    try {
        val ack = json.decodeFromJsonElement<AnswerAckDto>(this)
        val accepted = gameInstant(ack.acceptedAt)
        val timing = snapshot.timing
        ack.status == "accepted" && gameUuid(ack.commandId) == attempt.commandId &&
            gameUuid(ack.questionInstanceId) == attempt.instanceId && ack.gameVersion >= 0 &&
            (timing.openedAt == null || accepted >= timing.openedAt) &&
            (timing.deadlineAt == null || accepted < timing.deadlineAt)
    } catch (_: IllegalArgumentException) {
        false
    }

internal fun JsonObject.matchesCommand(json: Json, attempt: HostCommandAttempt): Boolean = try {
    val ack = json.decodeFromJsonElement<GameCommandAckDto>(this)
    ack.status == "accepted" && gameUuid(ack.commandId) == attempt.commandId
} catch (_: IllegalArgumentException) {
    false
}

private fun invalidAck() = RoomFailure(AppFailure.InvalidServerData, uncertain = true)

private const val ALREADY_ANSWERED = 33002
