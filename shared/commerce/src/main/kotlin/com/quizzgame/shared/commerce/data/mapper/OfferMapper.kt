package com.quizzgame.shared.commerce.data.mapper

import com.quizzgame.core.payment.PaymentProduct
import com.quizzgame.core.payment.StoreOffer
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.OfferKind
import com.quizzgame.shared.commerce.data.dto.OfferDto
import com.quizzgame.shared.commerce.data.dto.PaymentOptionDto
import com.quizzgame.shared.commerce.domain.entity.CommerceTarget
import com.quizzgame.shared.commerce.domain.entity.OfferedProduct
import com.quizzgame.shared.commerce.domain.entity.RentalTerms
import java.time.Instant

internal fun OfferDto.toProduct(target: CommerceTarget, provider: String, serverTime: Instant): OfferedProduct? {
    val offerKind = OfferKind.entries.singleOrNull { it.wireId == kind } ?: return null
    val modes = scope.modeIds.asModes()
    require(scope.entryId == target.entryId && target.modeId in modes)
    val option = paymentOptions.singleOrNull { it.provider == provider && it.priceSource == "provider" }
    val quote = option?.quoteExpiresAt?.let(Instant::parse)
    val rental = rentalTerms(offerKind)
    val termsValid = offerKind != OfferKind.RENT || rental != null
    val product = option?.product()?.takeIf { termsValid }
    val eligibleQuote = quote?.takeIf { it > serverTime }
    return if (option == null || product == null || eligibleQuote == null) {
        null
    } else {
        OfferedProduct(offerId.asId(), offerKind, modes, rental, product, option.quoteId.asId(), eligibleQuote)
    }
}

internal fun OfferedProduct.matchesStore(store: StoreOffer): Boolean {
    if (store.product != product) return false
    val terms = rental ?: return store.rental == null
    return terms.activateBefore == null && store.rental?.activationWindowSeconds == null &&
        store.rental?.playSeconds == terms.durationSeconds
}

private fun OfferDto.rentalTerms(kind: OfferKind): RentalTerms? = when (kind) {
    OfferKind.BUY  -> {
        require(terms.durationSeconds == null && terms.activation == null && terms.activateBefore == null)
        null
    }

    OfferKind.RENT -> terms.durationSeconds?.takeIf { it == RentalSeconds && terms.activation == "firstGameStart" }
        ?.let { RentalTerms(it, terms.activateBefore?.let(Instant::parse)) }
}

private fun PaymentOptionDto.product(): PaymentProduct? =
    purchaseOptionId?.takeIf(String::isNotBlank)?.let { PaymentProduct(productId.asId(), it.asId()) }

internal fun List<String>.asModes(): Set<GameModeId> =
    map(::GameModeId).toSet().also { require(it.isNotEmpty() && it.size == size) }

internal fun String.asId(): String = also { require(isNotBlank() && length <= MaxCommerceIdLength) }

private const val RentalSeconds = 604800L

private const val MaxCommerceIdLength = 256
