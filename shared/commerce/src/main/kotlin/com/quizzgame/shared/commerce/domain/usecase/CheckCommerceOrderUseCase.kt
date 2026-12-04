package com.quizzgame.shared.commerce.domain.usecase

import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.OrderStatus
import javax.inject.Inject

class CheckCommerceOrderUseCase @Inject constructor(
    private val restorePurchasesUseCase: RestorePurchasesUseCase,
    private val loadCommerceOrderUseCase: LoadCommerceOrderUseCase,
) {
    /** Сверяет доступные покупки и запрашивает подтверждённое состояние заказа. */
    suspend operator fun invoke(orderId: String): CommerceResult<OrderStatus> {
        restorePurchasesUseCase()
        return loadCommerceOrderUseCase(orderId)
    }
}
