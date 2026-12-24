package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class GameAnswerDto(
    val status: String,
    val commandId: String? = null,
    val selection: List<String>? = null,
    val acceptedAt: String? = null,
)
