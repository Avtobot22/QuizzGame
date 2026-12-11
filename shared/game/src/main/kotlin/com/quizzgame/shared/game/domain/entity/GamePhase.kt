package com.quizzgame.shared.game.domain.entity

enum class GamePhase {
    PREPARING, COUNTDOWN, QUESTION_OPEN, QUESTION_CLOSED, REVEAL, LEADERBOARD, ROUND_SUMMARY,
    WAITING_FOR_HOST, FINISHED, ABORTED;

    val terminal: Boolean get() = this == FINISHED || this == ABORTED
}
