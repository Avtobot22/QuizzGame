package com.quizzgame.shared.game.data.session

import com.quizzgame.shared.game.domain.entity.AnswerSubmissionState
import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.domain.entity.GamePhaseKey
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.repository.RoomGameKey
import com.quizzgame.shared.room.domain.repository.RoomGameOperation
import com.quizzgame.shared.room.domain.repository.RoomGameTransport
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.util.UUID

internal class GameMutations(
    private val transport: RoomGameTransport,
    private val clock: GameClock,
    private val json: Json,
    private val lock: Mutex,
    private val screen: MutableStateFlow<GameId?>,
    private val session: MutableStateFlow<GameSession?>,
    private val projections: GameProjectionSync,
) {
    suspend fun submit(phase: GamePhaseKey, selection: List<String>, retry: Boolean) {
        val request = lock.withLock {
            val current = commandSession(phase) ?: return@withLock null
            val next = current.prepareAnswer(selection, retry, clock.now()) ?: return@withLock null
            session.value = next
            next.key to requireNotNull(next.answerAttempt)
        } ?: return
        val (key, attempt) = request
        val next = send(key, RoomGameOperation.ANSWER, attempt.commandId, attempt.body) { current, result ->
            when {
                current.answerAttempt !== attempt -> null
                result != null -> current.applyAnswer(result, json)
                else -> current.copy(
                    state = current.state.copy(submission = AnswerSubmissionState.Unknown(attempt.selection)),
                )
            }
        }
        if (next?.state?.submission is AnswerSubmissionState.Unknown) projections.refresh(key)
    }

    suspend fun command(phase: GamePhaseKey, command: GameCommand) {
        val request = lock.withLock {
            val current = commandSession(phase) ?: return@withLock null
            val next = current.prepareHostCommand(command, clock.now()) ?: return@withLock null
            session.value = next
            next.key to requireNotNull(next.hostAttempt)
        } ?: return
        val (key, attempt) = request
        val next = send(key, RoomGameOperation.COMMAND, attempt.commandId, attempt.body) { current, result ->
            when {
                current.hostAttempt !== attempt -> null
                result != null -> current.applyHostCommand(result, json)
                else -> current.copy(state = current.state.copy(commandPending = false))
            }
        }
        if (next != null && (next.hostAttempt != null || next.state.failure == null)) projections.refresh(key)
    }

    private suspend fun send(
        key: RoomGameKey,
        operation: RoomGameOperation,
        commandId: UUID,
        body: JsonObject,
        complete: (GameSession, RoomResult<JsonObject>?) -> GameSession?,
    ): GameSession? {
        var result: RoomResult<JsonObject>? = null
        val updated: GameSession?
        try {
            result = transport.request(key, operation, commandId, body)
        } finally {
            updated = withContext(NonCancellable) {
                lock.withLock {
                    val current = session.value?.takeIf { it.liveKey == key } ?: return@withLock null
                    complete(current, result)?.also { session.value = it }
                }
            }
        }
        return updated
    }

    private fun commandSession(phase: GamePhaseKey): GameSession? = session.value?.takeIf {
        it.state.snapshot?.key == phase && screen.value == phase.game && it.liveKey != null
    }
}
