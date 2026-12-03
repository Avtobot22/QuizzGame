package com.quizzgame.shared.commerce.domain.usecase

import com.quizzgame.core.payment.PaymentLaunch
import com.quizzgame.shared.commerce.domain.scenario.CheckoutCoordinator
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ObserveCheckoutCancellationUseCase @Inject constructor(private val checkout: CheckoutCoordinator) {
    operator fun invoke(orderId: String) = checkout.lastStoreReturn
        .filterNotNull()
        .filter { it.id == orderId && it.outcome == PaymentLaunch.CANCELLED }
        .map { Unit }
}
