package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class GameFormatDto(
    val kind: String,
    val version: Int,
    val minSelections: Int? = null,
    val maxSelections: Int? = null,
)
