package com.quizzgame.core.payment

import android.app.Activity
import kotlinx.coroutines.flow.Flow

interface PaymentGateway {

    val provider: String
    val updates: Flow<PaymentUpdate>

    suspend fun resolveOffers(products: Set<PaymentProduct>): PaymentResult<List<StoreOffer>>
    suspend fun prepare(product: PaymentProduct): PaymentResult<PreparedPayment>
    suspend fun queryPurchases(): PaymentResult<List<PaymentEvidence>>
}

fun interface PaymentUiHost {

    fun foregroundActivity(): Activity?
}

interface PreparedPayment {

    val offer: StoreOffer

    fun launch(host: PaymentUiHost, binding: PaymentBinding): PaymentLaunch
}

data class PaymentProduct(val productId: String, val optionId: String)

data class StoreOffer(
    val product: PaymentProduct,
    val price: StorePrice,
    val rental: StoreRental?,
)

data class StorePrice(val formatted: String, val currency: String, val micros: Long)
data class StoreRental(val playSeconds: Long, val activationWindowSeconds: Long?)

data class PaymentBinding(val account: String, val order: String) {

    override fun toString(): String = "PaymentBinding(<redacted>)"
}

class PaymentEvidence(
    val provider: String,
    val receipt: String,
    val binding: PaymentBinding,
    val pending: Boolean,
) {

    override fun toString(): String = "PaymentEvidence(<redacted>)"
}

sealed interface PaymentResult<out T> {
    data class Available<T>(val value: T) : PaymentResult<T>
    data class Failed(val reason: PaymentIssue) : PaymentResult<Nothing>
}

enum class PaymentIssue {
    UNAVAILABLE,
    CONNECTION_LOST,
    NOT_ELIGIBLE,
}

enum class PaymentLaunch {
    OPENED,
    CANCELLED,
    ALREADY_OWNED,
    UNAVAILABLE,
    UNCERTAIN,
}

sealed interface PaymentUpdate {
    data class Purchases(val evidence: List<PaymentEvidence>) : PaymentUpdate
    data class Returned(val outcome: PaymentLaunch) : PaymentUpdate
}
