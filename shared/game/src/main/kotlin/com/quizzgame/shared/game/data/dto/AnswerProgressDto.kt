package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class AnswerProgressDto(
    val answeredCount: Int,
    val eligibleCount: Int,
)
