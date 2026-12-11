package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class GameResultDto(
    val finishedAt: String,
    val reason: String,
    val standings: List<GameStandingDto>,
    val questionCount: Int,
    val partial: Boolean,
    val self: GameStatisticsDto? = null,
)
