package com.quizzgame.feature.commerce.paymentstatus.tv.presentation

import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.OrderStatus

internal data class TvPaymentStatusState(
    val response: CommerceResult<OrderStatus>? = null,
    val checking: Boolean = false,
    val destination: TvPaymentStatusDestination? = null,
)
