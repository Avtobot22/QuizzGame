package com.quizzgame.shared.commerce.data

import com.quizzgame.core.network.api.ApiCallExecutor
import com.quizzgame.core.network.auth.AuthPolicy
import com.quizzgame.core.network.auth.ReplayPolicy
import com.quizzgame.core.network.auth.RequestPolicy
import com.quizzgame.core.payment.PaymentEvidence
import com.quizzgame.core.payment.PaymentGateway
import com.quizzgame.shared.catalog.data.mapper.toCursorPage
import com.quizzgame.shared.catalog.data.mapper.toModeAccess
import com.quizzgame.shared.commerce.data.api.CommerceApi
import com.quizzgame.shared.commerce.data.dto.ConfirmDto
import com.quizzgame.shared.commerce.data.dto.CreateOrderDto
import com.quizzgame.shared.commerce.data.dto.EvidenceDto
import com.quizzgame.shared.commerce.data.dto.ReconcileDto
import com.quizzgame.shared.commerce.data.mapper.mapCommerce
import com.quizzgame.shared.commerce.data.mapper.toEntitlement
import com.quizzgame.shared.commerce.data.mapper.toGamePreview
import com.quizzgame.shared.commerce.data.mapper.toOrder
import com.quizzgame.shared.commerce.data.mapper.toProduct
import com.quizzgame.shared.commerce.domain.entity.CommerceOffer
import com.quizzgame.shared.commerce.domain.entity.CommercePage
import com.quizzgame.shared.commerce.domain.entity.CommerceTarget
import com.quizzgame.shared.commerce.domain.entity.OfferedProducts
import com.quizzgame.shared.commerce.domain.repository.CommerceRepository
import java.time.Instant
import javax.inject.Inject

internal class CommerceRepositoryImpl @Inject constructor(
    private val executor: ApiCallExecutor,
    private val gateway: PaymentGateway,
) : CommerceRepository {
    private val provider get() = gateway.provider

    override suspend fun offers(target: CommerceTarget, owner: Long?) =
        executor.call(CommerceApi::class.java) {
            val policy = owner?.let(::readPolicy) ?: RequestPolicy(AuthPolicy.OPTIONAL, ReplayPolicy.AFTER_REFRESH_ONCE)
            offers(target.entryId, target.modeId.value, provider, policy)
        }.mapCommerce { response ->
            require(response.entryId == target.entryId && response.modeId == target.modeId.value)
            val serverTime = Instant.parse(response.serverTime)
            val products = response.offers.mapNotNull { it.toProduct(target, provider, serverTime) }
            require(products.distinctBy { it.id }.size == products.size)
            OfferedProducts(response.access.toModeAccess(), products, response.gamePreview.toGamePreview())
        }

    override suspend fun create(offer: CommerceOffer, owner: Long, key: String) =
        executor.call(CommerceApi::class.java) {
            val body = CreateOrderDto(
                offer.target.entryId,
                offer.target.modeId.value,
                offer.id,
                offer.quoteId,
                provider,
                provider,
            )
            create(body, key, writePolicy(owner))
        }.mapCommerce(writing = true) {
            it.toOrder(provider).also { order ->
                require(order.status.target == offer.target && order.offerId == offer.id)
            }
        }

    override suspend fun order(id: String, owner: Long) =
        executor.call(CommerceApi::class.java) { order(id, readPolicy(owner)) }.mapCommerce {
            it.toOrder(provider).also { order -> require(order.status.orderId == id) }
        }

    override suspend fun orders(cursor: String?, owner: Long) =
        executor.call(CommerceApi::class.java) { orders(cursor, PAGE_SIZE, readPolicy(owner)) }.mapCommerce {
            CommercePage(it.items.map { dto -> dto.toOrder(provider) }, it.page.toCursorPage(it.items.isEmpty()))
        }

    override suspend fun confirm(id: String, evidence: PaymentEvidence, owner: Long, key: String) =
        executor.call(CommerceApi::class.java) {
            confirm(id, ConfirmDto(evidence.toDto()), key, writePolicy(owner))
        }.mapCommerce(writing = true) {
            it.toOrder(provider).also { order -> require(order.status.orderId == id) }
        }

    override suspend fun reconcile(evidence: PaymentEvidence, owner: Long, key: String) =
        executor.call(CommerceApi::class.java) {
            reconcile(ReconcileDto(evidence.toDto(), provider), key, writePolicy(owner))
        }.mapCommerce(writing = true) { it.toOrder(provider) }

    override suspend fun entitlements(cursor: String?, owner: Long) =
        executor.call(CommerceApi::class.java) { entitlements(cursor, PAGE_SIZE, readPolicy(owner)) }.mapCommerce {
            CommercePage(it.items.map { dto -> dto.toEntitlement() }, it.page.toCursorPage(it.items.isEmpty()))
        }

    private fun PaymentEvidence.toDto() = EvidenceDto(provider, receipt)
}

private fun readPolicy(owner: Long) = RequestPolicy(AuthPolicy.REQUIRED, ReplayPolicy.AFTER_REFRESH_ONCE, owner)
private fun writePolicy(owner: Long) = RequestPolicy(AuthPolicy.REQUIRED, ReplayPolicy.NEVER, owner)
private const val PAGE_SIZE = 30
