package com.quizzgame.core.payment.googleplay

import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
import com.quizzgame.core.payment.PaymentBinding
import com.quizzgame.core.payment.PaymentEvidence
import com.quizzgame.core.payment.PaymentIssue
import com.quizzgame.core.payment.PaymentLaunch
import com.quizzgame.core.payment.PaymentResult

internal val BillingResult.ok: Boolean get() = responseCode == BillingResponseCode.OK

internal fun BillingResult.launchOutcome(): PaymentLaunch = when (responseCode) {
    BillingResponseCode.OK                 -> PaymentLaunch.OPENED
    BillingResponseCode.USER_CANCELED      -> PaymentLaunch.CANCELLED
    BillingResponseCode.ITEM_ALREADY_OWNED -> PaymentLaunch.ALREADY_OWNED
    BillingResponseCode.BILLING_UNAVAILABLE, BillingResponseCode.FEATURE_NOT_SUPPORTED,
    BillingResponseCode.ITEM_UNAVAILABLE, BillingResponseCode.DEVELOPER_ERROR,
    -> PaymentLaunch.UNAVAILABLE

    else                                   -> PaymentLaunch.UNCERTAIN
}

internal inline fun <T> BillingResult.toPaymentResult(onSuccess: () -> T): PaymentResult<T> = when (launchOutcome()) {
    PaymentLaunch.OPENED      -> PaymentResult.Available(onSuccess())
    PaymentLaunch.UNAVAILABLE -> PaymentResult.Failed(PaymentIssue.UNAVAILABLE)
    else                      -> PaymentResult.Failed(PaymentIssue.CONNECTION_LOST)
}

internal fun Purchase.evidence(provider: String): PaymentEvidence? {
    val pending = purchaseState == Purchase.PurchaseState.PENDING
    val binding = accountIdentifiers?.let { identifiers ->
        val account = identifiers.obfuscatedAccountId
        val order = identifiers.obfuscatedProfileId
        if (account.isNullOrBlank() || order.isNullOrBlank()) {
            null
        } else {
            PaymentBinding(account, order)
        }
    } ?: return null
    return if (pending || purchaseState == Purchase.PurchaseState.PURCHASED) {
        PaymentEvidence(provider, purchaseToken, binding, pending)
    } else {
        null
    }
}
