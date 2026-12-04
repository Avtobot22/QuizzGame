package com.quizzgame.shared.commerce.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class EvidenceDto(
    val provider: String,
    val purchaseToken: String,
) {
    override fun toString(): String = "EvidenceDto(<redacted>)"
}
