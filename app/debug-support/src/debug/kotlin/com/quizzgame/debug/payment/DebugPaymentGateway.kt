package com.quizzgame.debug.payment

import com.quizzgame.core.payment.PaymentBinding
import com.quizzgame.core.payment.PaymentEvidence
import com.quizzgame.core.payment.PaymentGateway
import com.quizzgame.core.payment.PaymentIssue
import com.quizzgame.core.payment.PaymentLaunch
import com.quizzgame.core.payment.PaymentProduct
import com.quizzgame.core.payment.PaymentResult
import com.quizzgame.core.payment.PaymentUiHost
import com.quizzgame.core.payment.PaymentUpdate
import com.quizzgame.core.payment.PreparedPayment
import com.quizzgame.core.payment.StoreOffer
import com.quizzgame.core.payment.StorePrice
import com.quizzgame.core.payment.StoreRental
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

/** Fake только для loopback-стенда. Никакого вызова Google Play. */
class DebugPaymentGateway(private val outcome: DebugPaymentOutcome) : PaymentGateway {
    override val provider: String = "googlePlay"
    private val channel = Channel<PaymentUpdate>(Channel.UNLIMITED)
    override val updates = channel.receiveAsFlow()
    private val purchases = mutableMapOf<PaymentBinding, PaymentEvidence>()

    override suspend fun resolveOffers(products: Set<PaymentProduct>) =
        PaymentResult.Available(products.mapNotNull(PaymentProduct::debugOffer))

    override suspend fun prepare(product: PaymentProduct): PaymentResult<PreparedPayment> {
        val offer = product.debugOffer() ?: return PaymentResult.Failed(PaymentIssue.NOT_ELIGIBLE)
        return PaymentResult.Available(object : PreparedPayment {
            override val offer = offer
            private var used = false

            override fun launch(host: PaymentUiHost, binding: PaymentBinding): PaymentLaunch {
                if (used || host.foregroundActivity() == null) return PaymentLaunch.CANCELLED
                used = true
                if (outcome == DebugPaymentOutcome.CANCELLED) return PaymentLaunch.CANCELLED
                val purchase = evidence(binding, outcome == DebugPaymentOutcome.PENDING)
                purchases[binding] = purchase
                channel.trySend(PaymentUpdate.Purchases(listOf(purchase)))
                return PaymentLaunch.OPENED
            }
        })
    }

    override suspend fun queryPurchases(): PaymentResult<List<PaymentEvidence>> {
        purchases.replaceAll { binding, _ -> evidence(binding, pending = false) }
        return PaymentResult.Available(purchases.values.toList())
    }

    private fun evidence(binding: PaymentBinding, pending: Boolean): PaymentEvidence {
        val phase = if (pending) "pending" else "purchased"
        return PaymentEvidence(provider, "mock-v1.${binding.account}.${binding.order}.$phase", binding, pending)
    }
}

enum class DebugPaymentOutcome { PURCHASED, PENDING, CANCELLED }

private fun PaymentProduct.debugOffer(): StoreOffer? {
    if (productId != "mock.quiz.friends") return null
    return when (optionId) {
        "buy" -> StoreOffer(this, StorePrice("US$4.99 (test)", "USD", MockBuyMicros), null)
        "rent" -> StoreOffer(
            this,
            StorePrice("US$2.99 (test)", "USD", MockRentMicros),
            StoreRental(MockRentalSeconds, null),
        )
        else -> null
    }
}

private const val MockBuyMicros = 4_990_000L
private const val MockRentMicros = 2_990_000L
private const val MockRentalSeconds = 604_800L
