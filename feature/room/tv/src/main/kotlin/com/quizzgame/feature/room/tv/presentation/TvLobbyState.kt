package com.quizzgame.feature.room.tv.presentation

import com.quizzgame.core.media.MediaSpec
import com.quizzgame.shared.room.domain.entity.session.RoomStreamState
import com.quizzgame.shared.room.domain.entity.session.endReason
import com.quizzgame.shared.room.domain.entity.session.gameStarted
import com.quizzgame.shared.room.domain.entity.session.visibleSnapshot
import com.quizzgame.shared.room.domain.entity.snapshot.RoomEntry
import com.quizzgame.shared.room.presentation.RoomLobbyCommandError

internal data class TvLobbyState(
    val stream: RoomStreamState = RoomStreamState.Connecting,
    val pendingCommand: TvLobbyIntent.Command? = null,
    val commandError: RoomLobbyCommandError<TvLobbyIntent.Command>? = null,
    val exited: Boolean = false,
    val cover: MediaSpec? = null,
    val lastEntry: RoomEntry? = null,
) {
    val sending get() = pendingCommand != null
    val exiting get() = pendingCommand == TvLobbyIntent.Close
    val exitError get() = commandError?.takeIf { it.command == TvLobbyIntent.Close }
    val snapshot get() = stream.visibleSnapshot
    val entry get() = snapshot?.entry ?: lastEntry
    val endReason get() = stream.endReason
    val gameStarted get() = stream.gameStarted
    val live get() = stream is RoomStreamState.Active
}
