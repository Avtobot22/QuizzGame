package com.quizzgame.shared.game.presentation

import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.ActiveGameState
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.room.domain.entity.session.RoomSession

fun GamePhase.titleResource(): Int = when (this) {
    GamePhase.PREPARING -> R.string.game_preparing
    GamePhase.COUNTDOWN -> R.string.game_countdown
    GamePhase.QUESTION_OPEN -> R.string.game_open
    GamePhase.QUESTION_CLOSED -> R.string.game_closed
    GamePhase.REVEAL -> R.string.game_reveal
    GamePhase.LEADERBOARD -> R.string.game_leaderboard
    GamePhase.ROUND_SUMMARY -> R.string.game_round_summary
    GamePhase.WAITING_FOR_HOST -> R.string.game_waiting
    GamePhase.FINISHED -> R.string.game_finished
    GamePhase.ABORTED -> R.string.game_aborted
}

val ActiveGameState.membershipOrNull: RoomSession?
    get() = when (this) {
        is ActiveGameState.Committed -> membership
        is ActiveGameState.Lobby -> membership
        is ActiveGameState.Reconnecting -> membership
        else -> null
    }

fun ActiveGameState.statusResource(): Int = when (this) {
    ActiveGameState.None, ActiveGameState.Checking -> R.string.game_checking
    is ActiveGameState.Reconnecting -> R.string.game_reconnecting
    is ActiveGameState.Failed -> R.string.game_storage
    is ActiveGameState.Lobby -> R.string.game_lobby
    is ActiveGameState.InGame -> R.string.game_running
    is ActiveGameState.WaitingForHost -> R.string.game_waiting
    is ActiveGameState.Finished -> R.string.game_finished
}

fun GameModeId.modeTitleResource(): Int? = when (this) {
    GameModeId.Friends -> R.string.game_friends
    GameModeId.Turbo -> R.string.game_turbo
    else -> null
}
