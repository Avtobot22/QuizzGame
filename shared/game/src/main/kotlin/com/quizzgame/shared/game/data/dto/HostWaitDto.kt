package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class HostWaitDto(
    val reconnectDeadline: String,
    val checkpoint: String,
)
