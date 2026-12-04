package com.quizzgame.feature.commerce.offer.mobile.presentation

import com.quizzgame.shared.catalog.domain.entity.GamePreview
import com.quizzgame.shared.commerce.domain.entity.CommerceOffer
import com.quizzgame.shared.commerce.domain.entity.CommerceResult

internal sealed interface MobileOfferState {
    data object Loading : MobileOfferState
    data class Ready(
        val offers: List<CommerceOffer>,
        val workingOfferId: String? = null,
        val problem: CommerceResult.Failure? = null,
        val orderId: String? = null,
        val gamePreview: GamePreview? = null,
    ) : MobileOfferState

    data class Error(val problem: CommerceResult.Failure) : MobileOfferState
}
