package com.quizzgame.shared.commerce.presentation

import com.quizzgame.shared.catalog.domain.entity.CommerceStatus
import com.quizzgame.shared.catalog.domain.entity.CommerceSummary
import com.quizzgame.shared.catalog.domain.entity.OfferKind
import com.quizzgame.shared.commerce.R

fun CommerceSummary.badgeResource(): Int? = when (status) {
    CommerceStatus.FREE, CommerceStatus.UNKNOWN -> null
    CommerceStatus.UNAVAILABLE -> R.string.catalog_commerce_unavailable
    CommerceStatus.UNLOCKED -> if (rentalState == null) {
        R.string.catalog_commerce_library
    } else {
        R.string.catalog_commerce_rental
    }
    CommerceStatus.PARTIAL -> R.string.catalog_commerce_partial
    CommerceStatus.LOCKED -> when (offerKinds) {
        setOf(OfferKind.BUY) -> R.string.catalog_commerce_buy
        setOf(OfferKind.RENT) -> R.string.catalog_commerce_rent
        else -> R.string.catalog_commerce_buy_or_rent
    }
}
