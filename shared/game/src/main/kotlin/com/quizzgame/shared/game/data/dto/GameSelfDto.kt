package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class GameSelfDto(
    val playerId: String,
    val participantId: String? = null,
    val score: Long,
    val answer: GameAnswerDto? = null,
    val answerResult: AnswerOutcomeDto? = null,
)
