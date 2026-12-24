package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class DistributionDto(
    val optionId: String,
    val count: Int,
    val voters: List<GameVoterDto>? = null,
)
