package com.quizzgame.feature.commerce.offer.tv.presentation

import com.quizzgame.shared.catalog.domain.entity.GamePreview
import com.quizzgame.shared.commerce.domain.entity.CommerceOffer
import com.quizzgame.shared.commerce.domain.entity.CommerceResult

internal sealed interface TvOfferState {
    data object Loading : TvOfferState
    data class Ready(
        val offers: List<CommerceOffer>,
        val workingOfferId: String? = null,
        val problem: CommerceResult.Failure? = null,
        val orderId: String? = null,
        val gamePreview: GamePreview? = null,
    ) : TvOfferState

    data class Error(val problem: CommerceResult.Failure) : TvOfferState
}
