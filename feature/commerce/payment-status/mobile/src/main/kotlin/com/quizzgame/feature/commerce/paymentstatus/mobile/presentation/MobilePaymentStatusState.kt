package com.quizzgame.feature.commerce.paymentstatus.mobile.presentation

import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.OrderStatus

internal data class MobilePaymentStatusState(
    val response: CommerceResult<OrderStatus>? = null,
    val checking: Boolean = false,
    val destination: MobilePaymentStatusDestination? = null,
)
