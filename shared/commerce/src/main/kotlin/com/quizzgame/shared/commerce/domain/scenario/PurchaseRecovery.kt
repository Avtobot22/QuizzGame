package com.quizzgame.shared.commerce.domain.scenario

import com.quizzgame.core.payment.PaymentBinding
import com.quizzgame.core.payment.PaymentEvidence
import com.quizzgame.core.payment.PaymentGateway
import com.quizzgame.core.payment.PaymentResult
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceOrder
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.OrderPhase
import com.quizzgame.shared.commerce.domain.entity.OrderStatus
import com.quizzgame.shared.commerce.domain.repository.CommerceRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Singleton
internal class PurchaseRecovery @Inject constructor(
    private val gateway: PaymentGateway,
    private val repository: CommerceRepository,
    private val session: CommerceSession,
    private val invalidation: CommerceInvalidation,
) {
    private val sync = Mutex()
    private val recent = mutableMapOf<PaymentBinding, SeenOrder>()
    private var recentOwner: Long? = null

    fun remember(order: CommerceOrder, owner: Long) {
        if (recentOwner != owner) {
            recent.clear()
            recentOwner = owner
        }
        order.recoveryBinding?.let { recent[it] = SeenOrder(order.status.orderId, order.status.phase) }
    }

    suspend fun restore(): CommerceResult<Unit> = sync.withLock {
        val owner = session.generation() ?: return@withLock CommerceResult.Failure(CommerceIssue.SIGN_IN)
        val purchases = withTimeoutOrNull(StoreRequestTimeoutMillis.milliseconds) { gateway.queryPurchases() }
        if (session.generation() != owner) return@withLock CommerceResult.Failure(CommerceIssue.SIGN_IN)
        if (purchases !is PaymentResult.Available) return@withLock CommerceResult.Failure(CommerceIssue.UNAVAILABLE)
        if (purchases.value.isEmpty()) return@withLock CommerceResult.Success(Unit)
        val orders = loadOrders(owner)
        if (orders is CommerceResult.Failure) return@withLock orders
        reconcile(purchases.value, owner, confirm = false)
    }

    suspend fun accept(evidence: List<PaymentEvidence>) = sync.withLock {
        val owner = session.generation() ?: return@withLock
        reconcile(evidence, owner, confirm = true)
    }

    suspend fun status(id: String): CommerceResult<OrderStatus> {
        val owner = session.generation() ?: return CommerceResult.Failure(CommerceIssue.SIGN_IN)
        val order = repository.order(id, owner)
        if (session.generation() != owner) return CommerceResult.Failure(CommerceIssue.SIGN_IN)
        return when (order) {
            is CommerceResult.Failure -> order
            is CommerceResult.Success -> {
                remember(order.value, owner)
                CommerceResult.Success(order.value.status)
            }
        }
    }

    private suspend fun loadOrders(
        owner: Long,
        cursor: String? = null,
        visited: MutableSet<String?> = mutableSetOf(),
    ): CommerceResult<Unit> {
        if (!visited.add(cursor) || visited.size > MaxOrderPages) return CommerceResult.Failure(CommerceIssue.NETWORK)
        return when (val response = repository.orders(cursor, owner)) {
            is CommerceResult.Failure -> response
            is CommerceResult.Success -> {
                if (session.generation() != owner) {
                    CommerceResult.Failure(CommerceIssue.SIGN_IN)
                } else {
                    response.value.items.forEach { remember(it, owner) }
                    val next = response.value.page.nextCursor
                    if (next == null) CommerceResult.Success(Unit) else loadOrders(owner, next, visited)
                }
            }
        }
    }

    private suspend fun reconcile(
        purchases: List<PaymentEvidence>,
        owner: Long,
        confirm: Boolean,
    ): CommerceResult<Unit> {
        var result: CommerceResult<Unit> = CommerceResult.Success(Unit)
        for (evidence in purchases.distinctBy { it.receipt }) {
            if (session.generation() != owner) return CommerceResult.Failure(CommerceIssue.SIGN_IN)
            val order = recent[evidence.binding]?.takeIf {
                recentOwner == owner && evidence.provider == gateway.provider && it.phase.needsRecovery
            } ?: continue
            val receipt = verify(order, evidence, owner, confirm)
            if (receipt is CommerceResult.Failure) result = receipt
        }
        return result
    }

    private suspend fun verify(
        order: SeenOrder,
        evidence: PaymentEvidence,
        owner: Long,
        confirm: Boolean,
    ): CommerceResult<Unit> {
        val key = evidence.idempotencyKey(order.id, confirm)
        val result = if (confirm) {
            repository.confirm(order.id, evidence, owner, key)
        } else {
            repository.reconcile(evidence, owner, key)
        }
        if (session.generation() != owner) return CommerceResult.Failure(CommerceIssue.SIGN_IN)
        return when (result) {
            is CommerceResult.Failure -> result
            is CommerceResult.Success -> recordVerification(order.id, evidence.binding, result.value.status)
        }
    }

    private fun recordVerification(id: String, binding: PaymentBinding, status: OrderStatus): CommerceResult<Unit> {
        if (status.orderId != id) return CommerceResult.Failure(CommerceIssue.CONFLICT)
        recent[binding] = SeenOrder(id, status.phase)
        if (!status.phase.needsRecovery) invalidation.refresh()
        return CommerceResult.Success(Unit)
    }
}

private data class SeenOrder(val id: String, val phase: OrderPhase)

private fun PaymentEvidence.idempotencyKey(id: String, confirm: Boolean): String =
    UUID.nameUUIDFromBytes("$id|$confirm|$pending|$receipt".encodeToByteArray()).toString()

private const val MaxOrderPages = 20
