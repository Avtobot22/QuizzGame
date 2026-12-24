package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class HostPresenceDto(
    val status: String,
    val reconnectDeadline: String? = null,
)
