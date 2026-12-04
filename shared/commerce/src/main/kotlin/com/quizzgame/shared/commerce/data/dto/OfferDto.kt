package com.quizzgame.shared.commerce.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class OfferDto(
    val offerId: String,
    val kind: String,
    val scope: ScopeDto,
    val terms: TermsDto,
    val paymentOptions: List<PaymentOptionDto>,
)
