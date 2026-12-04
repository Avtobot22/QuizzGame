package com.quizzgame.shared.commerce.data.mapper

import com.quizzgame.core.payment.PaymentBinding
import com.quizzgame.core.payment.PaymentProduct
import com.quizzgame.shared.catalog.data.dto.commerce.ModeAccessDto
import com.quizzgame.shared.catalog.data.mapper.toModeAccess
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.ModeAccessStatus
import com.quizzgame.shared.commerce.data.dto.CheckoutDto
import com.quizzgame.shared.commerce.data.dto.EntitlementDto
import com.quizzgame.shared.commerce.data.dto.OrderDto
import com.quizzgame.shared.commerce.domain.entity.Checkout
import com.quizzgame.shared.commerce.domain.entity.CommerceEntitlement
import com.quizzgame.shared.commerce.domain.entity.CommerceOrder
import com.quizzgame.shared.commerce.domain.entity.CommerceTarget
import com.quizzgame.shared.commerce.domain.entity.OrderPhase
import com.quizzgame.shared.commerce.domain.entity.OrderStatus
import java.time.Instant
import java.util.UUID

internal fun OrderDto.toOrder(providerId: String): CommerceOrder {
    require(provider == providerId && channel == providerId)
    val target = CommerceTarget(UUID.fromString(entryId).toString(), GameModeId(modeId))
    val phase = requireNotNull(OrderPhase.entries.singleOrNull { it.wire == status })
    val bound = checkout?.toCheckout(providerId)
    require((phase == OrderPhase.REQUIRES_ACTION) == (bound != null))
    require(Instant.parse(updatedAt) >= Instant.parse(createdAt))
    if (phase == OrderPhase.FULFILLED) {
        val grant = requireNotNull(entitlement).toEntitlement()
        require(!grant.revoked && grant.entryId == target.entryId && target.modeId in grant.modeIds)
        require(entitlement.sourceOrderId == orderId)
    }
    val recovery = recoveryBinding?.let { binding(it.accountBinding, it.orderBinding) } ?: bound?.binding
    require(bound == null || recovery == bound.binding)
    return CommerceOrder(OrderStatus(orderId.asId(), target, phase), offerId.asId(), bound, recovery)
}

internal fun EntitlementDto.toEntitlement(): CommerceEntitlement {
    val access = ModeAccessDto(status, expiresAt, activateBefore).toModeAccess()
    val revoked = status == "revoked"
    require(
        when (kind) {
            "permanent" -> access.status == ModeAccessStatus.OWNED || revoked
            "rental"    -> access.status in rentalStatuses || revoked
            else        -> false
        },
    )
    val granted = Instant.parse(grantedAt)
    val activated = activatedAt?.let(Instant::parse)
    require(activated == null || activated >= granted)
    if (access.status == ModeAccessStatus.RENTAL_ACTIVE) require(activated != null && access.expiresAt!! > activated)
    sourceOrderId.asId()
    return CommerceEntitlement(
        entitlementId.asId(),
        UUID.fromString(entryId).toString(),
        modeIds.asModes(),
        access,
        revoked,
        granted,
        title,
        gamePreview.toGamePreview(),
    )
}

private fun CheckoutDto.toCheckout(providerId: String): Checkout {
    require(provider == providerId)
    return Checkout(
        PaymentProduct(productId.asId(), purchaseOptionId.asId()),
        binding(accountBinding, orderBinding),
        Instant.parse(expiresAt),
    )
}

private fun binding(account: String, order: String): PaymentBinding {
    require(listOf(account, order).all { it.isNotBlank() && it.length <= STORE_BINDING_MAX_LENGTH })
    return PaymentBinding(account, order)
}

private val rentalStatuses = setOf(
    ModeAccessStatus.RENTAL_READY,
    ModeAccessStatus.RENTAL_ACTIVE,
    ModeAccessStatus.RENTAL_EXPIRED,
)

private const val STORE_BINDING_MAX_LENGTH = 64
