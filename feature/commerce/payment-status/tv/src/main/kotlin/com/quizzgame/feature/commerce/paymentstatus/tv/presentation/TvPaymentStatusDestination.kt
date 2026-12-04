package com.quizzgame.feature.commerce.paymentstatus.tv.presentation

internal sealed interface TvPaymentStatusDestination {
    data object Back : TvPaymentStatusDestination
    data class Modes(val entryId: String) : TvPaymentStatusDestination
}
