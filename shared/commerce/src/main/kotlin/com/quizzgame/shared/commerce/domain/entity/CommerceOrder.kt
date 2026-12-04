package com.quizzgame.shared.commerce.domain.entity

import com.quizzgame.core.payment.PaymentBinding
import com.quizzgame.core.payment.PaymentProduct
import java.time.Instant

data class OrderStatus(
    val orderId: String,
    val target: CommerceTarget,
    val phase: OrderPhase,
)

enum class OrderPhase(val wire: String) {
    REQUIRES_ACTION("requiresAction"),
    PENDING("pending"),
    VERIFYING("verifying"),
    FULFILLED("fulfilled"),
    FAILED("failed"),
    CANCELLED("cancelled"),
    EXPIRED("expired"),
    REFUNDED("refunded"),
    REVOKED("revoked"),
    ;

    val needsRecovery: Boolean get() = this == REQUIRES_ACTION || this == PENDING || this == VERIFYING
}

internal class CommerceOrder(
    val status: OrderStatus,
    val offerId: String,
    val checkout: Checkout?,
    val recoveryBinding: PaymentBinding?,
)

internal class Checkout(
    val product: PaymentProduct,
    val binding: PaymentBinding,
    val expiresAt: Instant,
)
