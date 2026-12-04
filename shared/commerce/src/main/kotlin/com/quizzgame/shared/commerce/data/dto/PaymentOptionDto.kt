package com.quizzgame.shared.commerce.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class PaymentOptionDto(
    val provider: String,
    val productId: String,
    val purchaseOptionId: String? = null,
    val priceSource: String,
    val quoteId: String,
    val quoteExpiresAt: String,
)
