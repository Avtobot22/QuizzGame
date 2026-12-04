package com.quizzgame.feature.commerce.paymentstatus.mobile.presentation

internal sealed interface MobilePaymentStatusIntent {
    data object Resumed : MobilePaymentStatusIntent
    data object Paused : MobilePaymentStatusIntent
    data object Check : MobilePaymentStatusIntent
    data object OpenModes : MobilePaymentStatusIntent
    data object NavigationHandled : MobilePaymentStatusIntent
}
