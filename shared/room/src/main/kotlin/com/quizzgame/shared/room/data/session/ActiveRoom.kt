package com.quizzgame.shared.room.data.session

import com.quizzgame.core.session.lifecycle.SessionState
import com.quizzgame.shared.room.data.command.endsMembership
import com.quizzgame.shared.room.data.storage.StoredRoom
import com.quizzgame.shared.room.data.stream.RoomStreamEvent
import com.quizzgame.shared.room.domain.entity.command.RoomCommand
import com.quizzgame.shared.room.domain.entity.result.RoomFailureReason
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.RoomStreamState
import com.quizzgame.shared.room.domain.entity.session.gameSessionId
import com.quizzgame.shared.room.domain.entity.snapshot.RoomPhase
import com.quizzgame.shared.room.domain.entity.snapshot.RoomSnapshot
import com.quizzgame.shared.room.domain.repository.RoomGameFrame
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.JsonPrimitive

internal class ActiveRoom(val saved: StoredRoom, var snapshot: RoomSnapshot?) {
    val state = MutableStateFlow<RoomStreamState>(RoomStreamState.Connecting)
    val subscription = RoomLobbySubscription(saved.self, state.asStateFlow())
    var latestVersion = snapshot?.version ?: -1L
        private set
    private var provisionalSnapshot = false
    var attendance = 0
    var frame: RoomGameFrame? = null
    val connected: Boolean
        get() = when (val stream = state.value) {
            is RoomStreamState.Active -> true
            is RoomStreamState.Started -> stream.connected
            else -> false
        }

    fun commandSnapshot(command: RoomCommand): RoomSnapshot? =
        if (command.endsMembership()) snapshot else (state.value as? RoomStreamState.Active)?.snapshot

    fun isValid(account: SessionState): Boolean = saved.invalidReason(account) == null

    fun applyExitSnapshot(result: RoomResult<RoomSnapshot>?): RoomFailureReason? = when (result) {
        is RoomResult.Success -> applySnapshot(result.value, connected)
        is RoomResult.Failed -> result.failure.reason.takeIf { result.failure.terminal }
        null -> null
    }

    fun applySnapshot(value: RoomSnapshot, connected: Boolean, provisional: Boolean = false): RoomFailureReason? {
        if (value.version < latestVersion) return null
        val cached = snapshot?.takeIf { it.version == value.version && (!provisionalSnapshot || provisional) }
        val latest = cached ?: value
        val self = saved.self
        val ended = when {
            latest.phase == RoomPhase.CLOSED -> RoomFailureReason.CLOSED
            self != null && latest.players.none { it.id == self } -> RoomFailureReason.REMOVED
            else -> null
        }
        if (ended == null) {
            latestVersion = latest.version
            if (snapshot?.gameSessionId != latest.gameSessionId && state.value.gameSessionId != latest.gameSessionId) {
                frame = null
            }
            snapshot = latest
            if (cached == null) provisionalSnapshot = provisional
            updateConnectionState(
                if (connected) RoomStreamState.Active(latest) else RoomStreamState.Reconnecting(latest),
            )
        }
        return ended
    }

    fun applyStarted(event: RoomStreamEvent.Started) {
        if (event.version < latestVersion) return
        latestVersion = event.version
        state.value = RoomStreamState.Started(event.gameSessionId, snapshot, connected = true)
    }

    fun applyGame(event: RoomStreamEvent.Game): Boolean {
        val roomId = event.payload["roomId"] as? JsonPrimitive
        val gameId = event.payload["gameSessionId"] as? JsonPrimitive
        val matchesRoom = roomId?.content == saved.id.toString()
        val matchesGame = gameId != null && gameId.content == state.value.gameSessionId?.toString()
        val current = frame
        val stale = current != null && event.version < current.version
        if (!matchesRoom || !matchesGame || stale) return false
        val conflicting = current?.conflict == true || current?.version == event.version &&
            current.payload - "serverTime" != event.payload - "serverTime"
        frame = RoomGameFrame(event.version, event.payload, conflicting)
        return true
    }

    fun updateConnectionState(next: RoomStreamState) {
        val started = state.value as? RoomStreamState.Started
        state.value = started?.copy(last = snapshot, connected = next is RoomStreamState.Active) ?: next
    }
}
