package com.quizzgame.shared.catalog.data.dto.commerce

import kotlinx.serialization.Serializable

@Serializable
data class CommerceSummaryDto(
    val status: String,
    val offerKinds: List<String>,
    val asOf: String,
    val rentalState: String? = null,
)
