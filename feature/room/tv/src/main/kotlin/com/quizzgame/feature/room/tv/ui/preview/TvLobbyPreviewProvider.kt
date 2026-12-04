package com.quizzgame.feature.room.tv.ui.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.core.error.failure.ConnectivityKind
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.feature.room.tv.presentation.TvLobbyIntent
import com.quizzgame.feature.room.tv.presentation.TvLobbyState
import com.quizzgame.shared.room.domain.entity.result.RoomFailure
import com.quizzgame.shared.room.domain.entity.result.RoomFailureReason
import com.quizzgame.shared.room.domain.entity.session.ParticipantId
import com.quizzgame.shared.room.domain.entity.session.RoomId
import com.quizzgame.shared.room.domain.entity.session.RoomStreamState
import com.quizzgame.shared.room.domain.entity.snapshot.RoomCapacity
import com.quizzgame.shared.room.domain.entity.snapshot.RoomConnection
import com.quizzgame.shared.room.domain.entity.snapshot.RoomEntry
import com.quizzgame.shared.room.domain.entity.snapshot.RoomInvite
import com.quizzgame.shared.room.domain.entity.snapshot.RoomParticipant
import com.quizzgame.shared.room.domain.entity.snapshot.RoomPermissions
import com.quizzgame.shared.room.domain.entity.snapshot.RoomPhase
import com.quizzgame.shared.room.domain.entity.snapshot.RoomPolicy
import com.quizzgame.shared.room.domain.entity.snapshot.RoomSnapshot
import com.quizzgame.shared.room.presentation.RoomLobbyCommandError
import java.time.Instant
import java.util.UUID

internal class TvLobbyPreviewProvider : PreviewParameterProvider<TvLobbyState> {
    private val expiry = Instant.parse("2027-01-01T18:00:00Z")
    private val roomId = RoomId(UUID(0, 1))
    private val maya = RoomParticipant(ParticipantId(UUID(0, 2)), "Майя", true, RoomConnection.CONNECTED)
    private val lev = RoomParticipant(ParticipantId(UUID(0, 3)), "Лев", false, RoomConnection.RECONNECTING)
    private val room = RoomSnapshot(
        roomId,
        RoomEntry(UUID(0, 4), "Кино на большом экране"),
        RoomPhase.LOBBY,
        3,
        RoomCapacity(2, 16),
        RoomPolicy(guestPlayersAllowed = true, allPlayersReadyRequired = true),
        listOf(maya, lev),
        RoomPermissions(canStart = false, canClose = true, canKick = true, canReady = false),
        expiry,
        RoomInvite("031482", "https://join.example.test/r/031482", expiry),
    )
    private val content = TvLobbyState(RoomStreamState.Active(room), cover = MediaSpec.Asset("quiz.cover.cinema"))
    private val kickError = RoomLobbyCommandError(
        TvLobbyIntent.Kick(lev.id),
        RoomFailure(AppFailure.Connectivity(ConnectivityKind.TIMEOUT), uncertain = true),
    )
    private val starting = room.copy(phase = RoomPhase.STARTING)
    private val started = RoomStreamState.Started(UUID(0, 5), starting)

    override val values = sequenceOf(
        TvLobbyState(),
        content,
        content.copy(stream = RoomStreamState.Active(room.copy(players = emptyList()))),
        content.copy(stream = RoomStreamState.Reconnecting(room)),
        content.copy(stream = RoomStreamState.Active(starting)),
        TvLobbyState(RoomStreamState.Ended(roomId, RoomFailureReason.CLOSED)),
        TvLobbyState(RoomStreamState.Failed(RoomFailure(AppFailure.InvalidServerData))),
        TvLobbyState(RoomStreamState.Reconnecting(last = null)),
        content.copy(
            commandError = RoomLobbyCommandError(TvLobbyIntent.Close, RoomFailure(AppFailure.InvalidServerData)),
        ),
        content.copy(stream = started),
        content.copy(stream = RoomStreamState.Active(room.copy(phase = RoomPhase.IN_GAME))),
        content.copy(commandError = kickError),
        content.copy(stream = RoomStreamState.Reconnecting(room), commandError = kickError),
        content.copy(stream = started.copy(connected = false)),
        content.copy(stream = RoomStreamState.Active(starting), cover = null),
        content.copy(stream = started, pendingCommand = TvLobbyIntent.Close),
        content.copy(
            stream = started,
            commandError = RoomLobbyCommandError(TvLobbyIntent.Close, kickError.failure),
        ),
        content.copy(
            stream = RoomStreamState.Failed(RoomFailure(AppFailure.Connectivity(ConnectivityKind.TIMEOUT))),
            lastEntry = room.entry,
        ),
    )
}
