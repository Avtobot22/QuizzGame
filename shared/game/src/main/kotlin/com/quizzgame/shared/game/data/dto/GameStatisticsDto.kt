package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class GameStatisticsDto(
    val correctCount: Int,
    val answeredCount: Int,
    val bestStreak: Int? = null,
)
