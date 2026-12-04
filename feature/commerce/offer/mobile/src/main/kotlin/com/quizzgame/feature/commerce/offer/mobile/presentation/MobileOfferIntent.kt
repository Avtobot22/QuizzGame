package com.quizzgame.feature.commerce.offer.mobile.presentation

internal sealed interface MobileOfferIntent {
    data object Retry : MobileOfferIntent
    data object OrderOpened : MobileOfferIntent
}
