package com.quizzgame.shared.game.data.session

import com.quizzgame.shared.game.domain.entity.ActiveGameState
import com.quizzgame.shared.game.domain.entity.GameConnectionState
import com.quizzgame.shared.game.domain.entity.GameFailure
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.domain.entity.GameState
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.gameSessionId
import com.quizzgame.shared.room.domain.entity.session.visibleSnapshot
import com.quizzgame.shared.room.domain.entity.snapshot.RoomGameStatus
import com.quizzgame.shared.room.domain.repository.RoomGameRoom

internal fun activeGame(result: RoomResult<RoomGameRoom?>?): ActiveGameState = when (result) {
    null -> ActiveGameState.Checking
    is RoomResult.Failed -> ActiveGameState.Failed(result.failure)
    is RoomResult.Success -> result.value?.toActiveGame() ?: ActiveGameState.None
}

private fun RoomGameRoom.toActiveGame(): ActiveGameState {
    if (!live) return ActiveGameState.Reconnecting(session)
    val room = stream.visibleSnapshot
    val game = stream.gameSessionId?.let { GameId(session.roomId, it) }
    if (game == null) {
        return room?.let { ActiveGameState.Lobby(session, it.entry) } ?: ActiveGameState.Reconnecting(session)
    }
    val summary = room?.activeGame
    return when (summary?.status) {
        RoomGameStatus.WAITING_FOR_HOST ->
            ActiveGameState.WaitingForHost(session, game, room.entry, summary, room.modeId)
        RoomGameStatus.FINISHED, RoomGameStatus.ABORTED ->
            ActiveGameState.Finished(session, game, room.entry, summary, room.modeId)
        RoomGameStatus.RUNNING, null -> ActiveGameState.InGame(session, game, room?.entry, summary, room?.modeId)
    }
}

internal fun visibleGameState(
    game: GameId,
    current: GameSession?,
    room: RoomResult<RoomGameRoom?>?,
    active: GameId?,
): GameState {
    val member = (room as? RoomResult.Success)?.value
    val sessionId = member?.stream?.gameSessionId
    val replaced = member != null && (member.live || sessionId != null) && sessionId != game.sessionId
    return when {
        room is RoomResult.Failed -> GameState(
            connection = GameConnectionState.RECONNECTING,
            failure = GameFailure.Transport(room.failure),
        )
        room is RoomResult.Success && (member?.session?.roomId != game.roomId || replaced) ->
            GameState(connection = GameConnectionState.MEMBERSHIP_ENDED)
        current?.id == game && current.room == member?.session && sessionId == game.sessionId ->
            current.state.copy(foreground = active == game && member.live && current.liveKey?.epoch == member.epoch)
        else -> GameState()
    }
}
