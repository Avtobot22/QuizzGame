package com.quizzgame.shared.commerce.data.dto

import com.quizzgame.core.media.data.dto.MediaDto
import kotlinx.serialization.Serializable

@Serializable
internal data class GamePreviewDto(
    val title: String? = null,
    val description: String? = null,
    val cover: MediaDto? = null,
    val modeTitles: Map<String, String> = emptyMap(),
)
