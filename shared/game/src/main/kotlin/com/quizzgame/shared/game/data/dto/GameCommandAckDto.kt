package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class GameCommandAckDto(
    val commandId: String,
    val status: String,
)
