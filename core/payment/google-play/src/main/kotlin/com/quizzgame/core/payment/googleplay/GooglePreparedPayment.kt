package com.quizzgame.core.payment.googleplay

import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingFlowParams
import com.quizzgame.core.payment.PaymentBinding
import com.quizzgame.core.payment.PaymentLaunch
import com.quizzgame.core.payment.PaymentUiHost
import com.quizzgame.core.payment.PreparedPayment

internal class GooglePreparedPayment(
    private val client: BillingClient,
    private var prepared: GoogleOffer?,
) : PreparedPayment {

    override val offer = checkNotNull(prepared).offer

    override fun launch(host: PaymentUiHost, binding: PaymentBinding): PaymentLaunch {
        val target = prepared ?: return PaymentLaunch.UNAVAILABLE
        prepared = null
        val activity = host.foregroundActivity() ?: return PaymentLaunch.CANCELLED
        val product = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(target.details)
            .setOfferToken(target.offerToken)
            .build()
        val flow = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(product))
            .setObfuscatedAccountId(binding.account)
            .setObfuscatedProfileId(binding.order)
            .build()
        return client.launchBillingFlow(activity, flow).launchOutcome()
    }
}
