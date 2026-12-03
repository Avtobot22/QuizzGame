package com.quizzgame.shared.commerce.domain.entity

import com.quizzgame.core.payment.PaymentProduct
import com.quizzgame.core.payment.StoreOffer
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.GamePreview
import com.quizzgame.shared.catalog.domain.entity.ModeAccess
import com.quizzgame.shared.catalog.domain.entity.OfferKind
import java.time.Instant

data class CommerceTarget(val entryId: String, val modeId: GameModeId)

data class CommerceOffers(
    val access: ModeAccess,
    val offers: List<CommerceOffer>,
    val gamePreview: GamePreview? = null,
)

internal data class OfferedProducts(
    val access: ModeAccess,
    val products: List<OfferedProduct>,
    val gamePreview: GamePreview?,
)

data class CommerceOffer(
    val id: String,
    val kind: OfferKind,
    val target: CommerceTarget,
    val coveredModes: Set<GameModeId>,
    val rental: RentalTerms?,
    val quoteId: String,
    val quoteExpiresAt: Instant,
    val store: StoreOffer,
)

data class RentalTerms(val durationSeconds: Long, val activateBefore: Instant?)

internal data class OfferedProduct(
    val id: String,
    val kind: OfferKind,
    val coveredModes: Set<GameModeId>,
    val rental: RentalTerms?,
    val product: PaymentProduct,
    val quoteId: String,
    val quoteExpiresAt: Instant,
)
