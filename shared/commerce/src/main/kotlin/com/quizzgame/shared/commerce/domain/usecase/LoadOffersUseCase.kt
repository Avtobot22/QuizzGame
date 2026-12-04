package com.quizzgame.shared.commerce.domain.usecase

import com.quizzgame.core.payment.PaymentGateway
import com.quizzgame.core.payment.PaymentResult
import com.quizzgame.shared.catalog.domain.entity.ModeAccessStatus
import com.quizzgame.shared.commerce.data.mapper.matchesStore
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceOffer
import com.quizzgame.shared.commerce.domain.entity.CommerceOffers
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.CommerceTarget
import com.quizzgame.shared.commerce.domain.entity.OfferedProduct
import com.quizzgame.shared.commerce.domain.repository.CommerceRepository
import com.quizzgame.shared.commerce.domain.scenario.CommerceSession
import com.quizzgame.shared.commerce.domain.scenario.StoreRequestTimeoutMillis
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

class LoadOffersUseCase @Inject internal constructor(
    private val repository: CommerceRepository,
    private val gateway: PaymentGateway,
    private val session: CommerceSession,
) {
    suspend operator fun invoke(target: CommerceTarget): CommerceResult<CommerceOffers> {
        val owner = session.generation()
        val result = when (val response = repository.offers(target, owner)) {
            is CommerceResult.Failure -> response
            is CommerceResult.Success -> {
                val (access, products, gamePreview) = response.value
                if (access.status == ModeAccessStatus.UNKNOWN || access.status == ModeAccessStatus.UNAVAILABLE) {
                    return CommerceResult.Failure(CommerceIssue.UNAVAILABLE)
                }
                prices(target, products).let {
                    when (it) {
                        is CommerceResult.Failure -> it
                        is CommerceResult.Success -> CommerceResult.Success(
                            CommerceOffers(access, it.value, gamePreview),
                        )
                    }
                }
            }
        }
        return if (session.generation() == owner) result else CommerceResult.Failure(CommerceIssue.SIGN_IN)
    }

    private suspend fun prices(
        target: CommerceTarget,
        products: List<OfferedProduct>,
    ): CommerceResult<List<CommerceOffer>> {
        val references = products.map { it.product }.toSet()
        val store = withTimeoutOrNull(StoreRequestTimeoutMillis) { gateway.resolveOffers(references) }
        if (store !is PaymentResult.Available) return CommerceResult.Failure(CommerceIssue.UNAVAILABLE)
        return CommerceResult.Success(
            products.mapNotNull { product ->
                val price = store.value.singleOrNull(product::matchesStore) ?: return@mapNotNull null
                CommerceOffer(
                    product.id,
                    product.kind,
                    target,
                    product.coveredModes,
                    product.rental,
                    product.quoteId,
                    product.quoteExpiresAt,
                    price,
                )
            },
        )
    }
}
