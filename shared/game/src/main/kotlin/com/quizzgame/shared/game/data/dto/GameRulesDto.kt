package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class GameRulesDto(
    val inputTopology: String,
    val pacing: String,
    val scorePolicy: String,
    val maxSpeedBonus: Int? = null,
)
