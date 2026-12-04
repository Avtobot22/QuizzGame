package com.quizzgame.shared.commerce.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class CheckoutDto(
    val provider: String,
    val productId: String,
    val purchaseOptionId: String,
    val accountBinding: String,
    val orderBinding: String,
    val expiresAt: String,
) {
    override fun toString(): String = "CheckoutDto(<redacted>)"
}
