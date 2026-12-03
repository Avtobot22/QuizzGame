package com.quizzgame.shared.catalog.domain.entity

import java.time.Instant

data class CommerceSummary(
    val status: CommerceStatus = CommerceStatus.UNKNOWN,
    val offerKinds: Set<OfferKind> = emptySet(),
    val rentalState: RentalState? = null,
    val asOf: Instant? = null,
)

enum class CommerceStatus { FREE, UNLOCKED, PARTIAL, LOCKED, UNAVAILABLE, UNKNOWN }
enum class OfferKind(val wireId: String) { BUY("buy"), RENT("rent") }
enum class RentalState { READY, ACTIVE }
