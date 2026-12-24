package com.quizzgame.shared.game.domain.entity

import java.time.Instant
import java.util.UUID

data class GameReveal(
    val correctOptionIds: Set<String>,
    val explanation: String?,
    val distribution: Map<String, Int>,
    val unanswered: Int,
    val voters: Map<String, List<GameVoter>> = emptyMap(),
)

data class GameVoter(val playerId: UUID, val name: String) {
    override fun toString() = "GameVoter(<redacted>)"
}

data class GameStanding(
    val playerId: UUID,
    val name: String,
    val rank: Int,
    val score: Long,
    val pointsAwarded: Long? = null,
) {
    override fun toString() = "GameStanding(<redacted>)"
}

data class GameResult(
    val finishedAt: Instant,
    val reason: String,
    val standings: List<GameStanding>,
    val questionCount: Int,
    val partial: Boolean,
    val self: GameStatistics?,
)

data class GameStatistics(val correctCount: Int, val answeredCount: Int, val bestStreak: Int?)
