package com.quizzgame.core.payment.googleplay

import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.quizzgame.core.payment.PaymentGateway
import com.quizzgame.core.payment.PaymentProduct
import com.quizzgame.core.payment.PaymentResult
import com.quizzgame.core.payment.PaymentUpdate
import com.quizzgame.core.payment.PreparedPayment
import com.quizzgame.core.payment.StoreOffer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class GooglePlayGateway @Inject constructor(@ApplicationContext context: Context) : PaymentGateway {

    override val provider: String = "googlePlay"
    private val messages = Channel<PaymentUpdate>(Channel.UNLIMITED)
    override val updates = messages.receiveAsFlow()
    private val connection = Mutex()
    private val client = BillingClient.newBuilder(context)
        .setListener { result, purchases ->
            val update = if (result.ok) {
                PaymentUpdate.Purchases(purchases.orEmpty().mapNotNull { it.evidence(provider) })
            } else {
                PaymentUpdate.Returned(result.launchOutcome())
            }
            messages.trySend(update)
        }
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .enableAutoServiceReconnection()
        .build()

    override suspend fun resolveOffers(products: Set<PaymentProduct>): PaymentResult<List<StoreOffer>> =
        when (val result = details(products)) {
            is PaymentResult.Failed    -> result
            is PaymentResult.Available -> PaymentResult.Available(result.value.map(GoogleOffer::offer))
        }

    override suspend fun prepare(product: PaymentProduct): PaymentResult<PreparedPayment> =
        when (val result = details(setOf(product))) {
            is PaymentResult.Failed    -> result
            is PaymentResult.Available -> result.value.singleOrNull()?.let {
                PaymentResult.Available(GooglePreparedPayment(client, it))
            } ?: PaymentResult.Failed(com.quizzgame.core.payment.PaymentIssue.NOT_ELIGIBLE)
        }

    override suspend fun queryPurchases() = connected {
        val parameters = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        suspendCancellableCoroutine { continuation ->
            client.queryPurchasesAsync(parameters) { result, purchases ->
                continuation.resume(result.toPaymentResult { purchases.mapNotNull { it.evidence(provider) } })
            }
        }
    }

    private suspend fun details(products: Set<PaymentProduct>): PaymentResult<List<GoogleOffer>> {
        if (products.isEmpty()) return PaymentResult.Available(emptyList())
        return connected {
            val parameters = QueryProductDetailsParams.newBuilder().setProductList(
                products.map(PaymentProduct::productId).distinct().map { id ->
                    QueryProductDetailsParams.Product.newBuilder().setProductId(id)
                        .setProductType(BillingClient.ProductType.INAPP).build()
                },
            ).build()
            suspendCancellableCoroutine { continuation ->
                client.queryProductDetailsAsync(parameters) { result, details ->
                    continuation.resume(
                        result.toPaymentResult {
                            products.mapNotNull { product -> details.productDetailsList.exactOffer(product) }
                        },
                    )
                }
            }
        }
    }

    private suspend fun <T> connected(action: suspend () -> PaymentResult<T>): PaymentResult<T> =
        when (val result = connect()) {
            is PaymentResult.Available -> action()
            is PaymentResult.Failed    -> result
        }

    private suspend fun connect(): PaymentResult<Unit> = connection.withLock {
        if (client.isReady) return@withLock PaymentResult.Available(Unit)
        suspendCancellableCoroutine { continuation ->
            client.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        continuation.resume(result.toPaymentResult { })
                    }

                    override fun onBillingServiceDisconnected() = Unit
                },
            )
        }
    }
}

private fun List<ProductDetails>.exactOffer(product: PaymentProduct): GoogleOffer? =
    singleOrNull { it.productId == product.productId }?.exactOffer(product)
