package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class PresenceAckDto(
    val presenceLeaseId: String,
    val expiresAt: String,
    val serverTime: String,
)
