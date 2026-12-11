package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class AnswerOutcomeDto(
    val correct: Boolean,
    val pointsAwarded: Long,
    val totalScore: Long,
    val streak: Int,
)
