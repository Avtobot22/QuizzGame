package com.quizzgame.core.payment.googleplay

import com.android.billingclient.api.ProductDetails
import com.quizzgame.core.payment.PaymentProduct
import com.quizzgame.core.payment.StoreOffer
import com.quizzgame.core.payment.StorePrice
import com.quizzgame.core.payment.StoreRental
import java.time.Duration
import java.time.format.DateTimeParseException

internal class GoogleOffer(val offer: StoreOffer, val details: ProductDetails, val offerToken: String)

internal fun ProductDetails.exactOffer(product: PaymentProduct): GoogleOffer? {
    val option = oneTimePurchaseOfferDetailsList.orEmpty().singleOrNull {
        it.purchaseOptionId == product.optionId && it.offerId == null && it.preorderDetails == null
    } ?: return null
    val token = option.offerToken?.takeIf(String::isNotBlank) ?: return null
    if (option.formattedPrice.isBlank() || option.priceAmountMicros <= 0) return null
    val rental = option.rentalDetails?.let {
        val play = it.rentalPeriod.durationSeconds() ?: return null
        val window = it.rentalExpirationPeriod?.let { period -> period.durationSeconds() ?: return null }
        StoreRental(play, window)
    }
    val price = StorePrice(option.formattedPrice, option.priceCurrencyCode, option.priceAmountMicros)
    return GoogleOffer(StoreOffer(product, price, rental), this, token)
}

private fun String.durationSeconds(): Long? = try {
    Duration.parse(this).seconds.takeIf { it > 0 }
} catch (_: DateTimeParseException) {
    null
}
