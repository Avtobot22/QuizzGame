package com.quizzgame.shared.commerce.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class CreateOrderDto(
    val entryId: String,
    val modeId: String,
    val offerId: String,
    val quoteId: String,
    val provider: String,
    val channel: String,
)
