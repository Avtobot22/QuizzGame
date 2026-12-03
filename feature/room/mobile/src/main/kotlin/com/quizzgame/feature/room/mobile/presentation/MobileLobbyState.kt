package com.quizzgame.feature.room.mobile.presentation

import com.quizzgame.shared.room.domain.entity.session.ParticipantId
import com.quizzgame.shared.room.domain.entity.session.RoomStreamState
import com.quizzgame.shared.room.domain.entity.session.endReason
import com.quizzgame.shared.room.domain.entity.session.gameStarted
import com.quizzgame.shared.room.domain.entity.session.visibleSnapshot
import com.quizzgame.shared.room.domain.entity.snapshot.RoomEntry
import com.quizzgame.shared.room.presentation.RoomLobbyCommandError

internal data class MobileLobbyState(
    val stream: RoomStreamState = RoomStreamState.Connecting,
    val self: ParticipantId? = null,
    val pendingCommand: MobileLobbyIntent.Command? = null,
    val commandError: RoomLobbyCommandError<MobileLobbyIntent.Command>? = null,
    val exited: Boolean = false,
    val gameInfo: MobileLobbyGameInfo? = null,
    val lastEntry: RoomEntry? = null,
) {
    val sending get() = pendingCommand != null
    val exiting get() = pendingCommand == MobileLobbyIntent.Leave
    val exitError get() = commandError?.takeIf { it.command == MobileLobbyIntent.Leave }
    val snapshot get() = stream.visibleSnapshot
    val entry get() = snapshot?.entry ?: lastEntry
    val endReason get() = stream.endReason
    val gameStarted get() = stream.gameStarted
    val live get() = stream is RoomStreamState.Active
}
