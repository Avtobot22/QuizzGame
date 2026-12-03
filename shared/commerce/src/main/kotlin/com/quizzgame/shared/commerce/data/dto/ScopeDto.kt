package com.quizzgame.shared.commerce.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class ScopeDto(
    val entryId: String,
    val modeIds: List<String>,
)
