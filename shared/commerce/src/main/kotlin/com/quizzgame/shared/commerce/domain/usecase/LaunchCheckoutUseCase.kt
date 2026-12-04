package com.quizzgame.shared.commerce.domain.usecase

import com.quizzgame.core.payment.PaymentUiHost
import com.quizzgame.shared.commerce.domain.entity.CommerceOffer
import com.quizzgame.shared.commerce.domain.scenario.CheckoutCoordinator
import javax.inject.Inject

class LaunchCheckoutUseCase @Inject constructor(private val checkout: CheckoutCoordinator) {
    /** Запускает checkout по явному действию пользователя с актуальным Android-хостом. */
    suspend operator fun invoke(offer: CommerceOffer, host: PaymentUiHost) = checkout.launch(offer, host)
}
