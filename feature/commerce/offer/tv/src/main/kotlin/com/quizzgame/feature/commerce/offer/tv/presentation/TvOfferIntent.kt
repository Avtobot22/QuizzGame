package com.quizzgame.feature.commerce.offer.tv.presentation

internal sealed interface TvOfferIntent {
    data object Retry : TvOfferIntent
    data object OrderOpened : TvOfferIntent
}
