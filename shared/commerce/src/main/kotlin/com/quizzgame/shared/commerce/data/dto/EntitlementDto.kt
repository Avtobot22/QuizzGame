package com.quizzgame.shared.commerce.data.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
internal data class EntitlementDto(
    val entitlementId: String,
    val entryId: String,
    val modeIds: List<String>,
    val kind: String,
    val status: String,
    val grantedAt: String,
    val sourceOrderId: String,
    val activatedAt: String? = null,
    val expiresAt: String? = null,
    val activateBefore: String? = null,
    val title: String? = null,
    val gamePreview: JsonElement? = null,
)
