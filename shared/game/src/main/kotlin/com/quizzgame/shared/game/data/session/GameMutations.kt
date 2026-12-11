package com.quizzgame.shared.game.data.session

import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.room.domain.repository.RoomGameOperation
import com.quizzgame.shared.room.domain.repository.RoomGameTransport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

internal class GameMutations(
    private val transport: RoomGameTransport,
    private val clock: GameClock,
    private val json: Json,
    private val lock: Mutex,
    private val screen: MutableStateFlow<GameId?>,
    private val session: MutableStateFlow<GameSession?>,
    private val projections: GameProjectionSync,
) {
    suspend fun submit(game: GameId, selection: List<String>, retry: Boolean) {
        val request = lock.withLock {
            val current = commandSession(game) ?: return@withLock null
            val next = current.prepareAnswer(selection, retry, clock.now()) ?: return@withLock null
            session.value = next
            next.key to requireNotNull(next.answerAttempt)
        } ?: return
        val (key, attempt) = request
        val result = transport.request(key, RoomGameOperation.ANSWER, attempt.commandId, attempt.body)
        val needsReconcile = lock.withLock {
            val current = session.value?.takeIf { it.liveKey == key && it.answerAttempt === attempt }
                ?: return@withLock false
            val next = current.applyAnswer(result, json)
            session.value = next
            next.state.failure != null
        }
        if (needsReconcile) projections.refresh(key)
    }

    suspend fun command(game: GameId, command: GameCommand) {
        val request = lock.withLock {
            val current = commandSession(game) ?: return@withLock null
            val next = current.prepareHostCommand(command, clock.now()) ?: return@withLock null
            session.value = next
            next.key to requireNotNull(next.hostAttempt)
        } ?: return
        val (key, attempt) = request
        val result = transport.request(key, RoomGameOperation.COMMAND, attempt.commandId, attempt.body)
        lock.withLock {
            val current = session.value?.takeIf { it.liveKey == key && it.hostAttempt === attempt } ?: return@withLock
            session.value = current.applyHostCommand(result, json)
        }
        projections.refresh(key)
    }

    private fun commandSession(game: GameId): GameSession? =
        session.value?.takeIf { it.id == game && screen.value == game && it.liveKey != null }
}
