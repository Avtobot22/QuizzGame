package com.quizzgame.shared.catalog.data.dto.commerce

import com.quizzgame.core.media.data.dto.MediaDto
import kotlinx.serialization.Serializable

@Serializable
data class GameModeDto(
    val modeId: String,
    val title: String,
    val available: Boolean,
    val requiresAuthentication: Boolean,
    val access: ModeAccessDto,
    val offerKinds: List<String>,
    val description: String? = null,
    val icon: MediaDto? = null,
)
