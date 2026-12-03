package com.quizzgame.feature.commerce.paymentstatus.tv.presentation

internal sealed interface TvPaymentStatusIntent {
    data object Resumed : TvPaymentStatusIntent
    data object Paused : TvPaymentStatusIntent
    data object Check : TvPaymentStatusIntent
    data object OpenModes : TvPaymentStatusIntent
    data object NavigationHandled : TvPaymentStatusIntent
}
