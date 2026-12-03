package com.quizzgame.feature.commerce.offer.mobile.ui.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.core.payment.PaymentProduct
import com.quizzgame.core.payment.StoreOffer
import com.quizzgame.core.payment.StorePrice
import com.quizzgame.core.payment.StoreRental
import com.quizzgame.feature.commerce.offer.mobile.presentation.MobileOfferState
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.GamePreview
import com.quizzgame.shared.catalog.domain.entity.OfferKind
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceOffer
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.CommerceTarget
import com.quizzgame.shared.commerce.domain.entity.RentalTerms
import java.time.Instant

internal class MobileOfferPreviewProvider : PreviewParameterProvider<MobileOfferState> {
    override val values: Sequence<MobileOfferState> = sequence {
        val id = "78e2b5b5-05e6-43f5-9580-2e88ec713002"
        val target = CommerceTarget(id, GameModeId.Friends)
        val date = Instant.parse("2026-11-28T09:00:00Z")
        val option = PaymentProduct("preview", "rent")
        val offer = CommerceOffer(
            "offer",
            OfferKind.RENT,
            target,
            setOf(target.modeId),
            RentalTerms(PreviewRentalSeconds, null),
            "quote",
            date,
            StoreOffer(option, StorePrice("$2.99", "USD", PreviewPriceMicros), StoreRental(PreviewRentalSeconds, null)),
        )
        val buy = offer.copy(
            id = "purchase",
            kind = OfferKind.BUY,
            coveredModes = setOf(target.modeId, GameModeId.Turbo),
            rental = null,
            store = StoreOffer(PaymentProduct("preview", "buy"), StorePrice("$4.99", "USD", PreviewBuyMicros), null),
        )
        val offers = listOf(buy, offer)
        val game = GamePreview(
            title = "Космос",
            description = "Планеты, звёзды и открытия, изменившие наше представление о Вселенной.",
            cover = MediaSpec.Asset("quiz.cover.space"),
        )
        val failure = CommerceResult.Failure(CommerceIssue.NETWORK, AppFailure.InvalidServerData)
        yield(MobileOfferState.Loading)
        yield(MobileOfferState.Ready(offers, gamePreview = game))
        yield(MobileOfferState.Ready(offers, gamePreview = game.copy(cover = MediaSpec.Placeholder)))
        yield(MobileOfferState.Ready(offers, workingOfferId = offer.id, gamePreview = game))
        yield(
            MobileOfferState.Ready(
                listOf(offer),
                problem = CommerceResult.Failure(CommerceIssue.PRICE_CHANGED),
                gamePreview = game,
            ),
        )
        yield(MobileOfferState.Ready(emptyList()))
        yield(MobileOfferState.Error(failure))
    }
}

private const val PreviewRentalSeconds = 604_800L
private const val PreviewPriceMicros = 2_990_000L
private const val PreviewBuyMicros = 4_990_000L
