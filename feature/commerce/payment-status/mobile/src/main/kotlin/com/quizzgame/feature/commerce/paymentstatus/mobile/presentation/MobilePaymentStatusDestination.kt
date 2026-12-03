package com.quizzgame.feature.commerce.paymentstatus.mobile.presentation

internal sealed interface MobilePaymentStatusDestination {
    data object Back : MobilePaymentStatusDestination
    data class Modes(val entryId: String) : MobilePaymentStatusDestination
}
