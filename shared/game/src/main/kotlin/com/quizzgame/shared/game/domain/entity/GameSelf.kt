package com.quizzgame.shared.game.domain.entity

import java.time.Instant
import java.util.UUID

data class GameSelf(val playerId: UUID, val score: Long, val answer: OwnAnswer?, val outcome: AnswerOutcome?)

sealed interface OwnAnswer {
    data object NotSubmitted : OwnAnswer
    data object Missed : OwnAnswer
    data class Accepted(val commandId: UUID, val selection: List<String>, val acceptedAt: Instant) : OwnAnswer
}

data class AnswerOutcome(val correct: Boolean, val points: Long, val totalScore: Long, val streak: Int)
