package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class GameRevealDto(
    val correctOptionIds: List<String>,
    val explanation: String? = null,
    val distribution: List<DistributionDto>,
    val unansweredCount: Int,
)
