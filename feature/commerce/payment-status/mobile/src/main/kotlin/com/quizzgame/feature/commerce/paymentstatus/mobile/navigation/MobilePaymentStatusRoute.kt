package com.quizzgame.feature.commerce.paymentstatus.mobile.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class MobilePaymentStatusRoute(val orderId: String) : NavKey
