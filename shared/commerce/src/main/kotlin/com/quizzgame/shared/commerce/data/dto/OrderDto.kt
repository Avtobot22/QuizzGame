package com.quizzgame.shared.commerce.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class OrderDto(
    val orderId: String,
    val entryId: String,
    val modeId: String,
    val offerId: String,
    val provider: String,
    val channel: String,
    val status: String,
    val createdAt: String,
    val updatedAt: String,
    val checkout: CheckoutDto? = null,
    val entitlement: EntitlementDto? = null,
    val recoveryBinding: RecoveryBindingDto? = null,
)
