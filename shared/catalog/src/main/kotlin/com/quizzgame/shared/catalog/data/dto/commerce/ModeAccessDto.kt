package com.quizzgame.shared.catalog.data.dto.commerce

import kotlinx.serialization.Serializable

@Serializable
data class ModeAccessDto(
    val status: String,
    val expiresAt: String? = null,
    val activateBefore: String? = null,
)
