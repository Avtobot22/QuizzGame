package com.quizzgame.feature.commerce.paymentstatus.tv.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class TvPaymentStatusRoute(val orderId: String) : NavKey
