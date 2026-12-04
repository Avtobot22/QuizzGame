package com.quizzgame.shared.commerce.domain.scenario

import com.quizzgame.core.payment.PaymentBinding
import com.quizzgame.core.payment.PaymentGateway
import com.quizzgame.core.payment.PaymentLaunch
import com.quizzgame.core.payment.PaymentResult
import com.quizzgame.core.payment.PaymentUiHost
import com.quizzgame.core.payment.PaymentUpdate
import com.quizzgame.shared.commerce.domain.entity.Checkout
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceOffer
import com.quizzgame.shared.commerce.domain.entity.CommerceOrder
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.OrderStatus
import com.quizzgame.shared.commerce.domain.repository.CommerceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class CheckoutCoordinator @Inject internal constructor(
    private val gateway: PaymentGateway,
    private val repository: CommerceRepository,
    private val session: CommerceSession,
    private val recovery: PurchaseRecovery,
) {

    private val process = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val operation = Mutex()
    private var activeStore: StoreSession? = null
    private val launchedOrders = mutableSetOf<String>()
    private var launchSequence = 0L
    private var requested: OrderRequest? = null
    private val storeReturn = MutableStateFlow<StoreReturn?>(null)
    val lastStoreReturn = storeReturn.asStateFlow()

    init {
        process.launch {
            gateway.updates.collect { update ->
                when (update) {
                    is PaymentUpdate.Purchases -> {
                        if (update.evidence.any { it.binding == activeStore?.binding }) activeStore = null
                        process.launch { recovery.accept(update.evidence) }
                    }

                    is PaymentUpdate.Returned  -> {
                        val active = activeStore
                        activeStore = null
                        if (active != null) {
                            if (update.outcome == PaymentLaunch.CANCELLED) launchedOrders.remove(active.id)
                            storeReturn.value = StoreReturn(active.id, update.outcome)
                        }
                        if (update.outcome != PaymentLaunch.CANCELLED) process.launch { recovery.restore() }
                    }
                }
            }
        }
    }

    suspend fun launch(offer: CommerceOffer, host: PaymentUiHost): CommerceResult<OrderStatus> {
        val owner = session.generation() ?: return CommerceResult.Failure(CommerceIssue.SIGN_IN)
        if (activeStore != null || !operation.tryLock()) return CommerceResult.Failure(CommerceIssue.ORDER_IN_PROGRESS)
        return try {
            start(offer, owner, host)
        } finally {
            operation.unlock()
        }
    }

    private suspend fun start(
        offer: CommerceOffer,
        owner: Long,
        host: PaymentUiHost,
    ): CommerceResult<OrderStatus> {
        storeReturn.value = null
        val existing = requested?.takeIf { it.owner == owner }
        if (existing != null && existing.uncertain && existing.quote != offer.quoteId) {
            return CommerceResult.Failure(CommerceIssue.UNKNOWN_OUTCOME)
        }
        val attempt = existing?.takeIf { it.quote == offer.quoteId }
            ?: OrderRequest(owner, offer.quoteId, UUID.randomUUID().toString())
        requested = attempt
        // Отмена экрана после отправки запроса не доказывает, что заказ не создан.
        attempt.uncertain = true
        return when (val result = repository.create(offer, owner, attempt.key)) {
            is CommerceResult.Failure -> {
                attempt.uncertain = result.issue in uncertainOrderIssues
                result
            }

            is CommerceResult.Success -> {
                attempt.uncertain = false
                if (session.generation() == owner) {
                    prepare(result.value, offer, owner, host)
                } else {
                    CommerceResult.Failure(CommerceIssue.SIGN_IN)
                }
            }
        }
    }

    private suspend fun prepare(
        order: CommerceOrder,
        offer: CommerceOffer,
        owner: Long,
        host: PaymentUiHost,
    ): CommerceResult<OrderStatus> {
        val checkout = order.checkout
        return when {
            checkout == null || order.status.orderId in launchedOrders                     -> CommerceResult.Success(
                order.status,
            )

            checkout.product != offer.store.product || checkout.expiresAt <= Instant.now() ->
                CommerceResult.Failure(CommerceIssue.QUOTE_EXPIRED)

            else                                                                           -> launchPrepared(
                order,
                checkout,
                offer,
                owner,
                host,
            )
        }
    }

    private suspend fun launchPrepared(
        order: CommerceOrder,
        checkout: Checkout,
        offer: CommerceOffer,
        owner: Long,
        host: PaymentUiHost,
    ): CommerceResult<OrderStatus> {
        val prepared = withTimeoutOrNull(StoreRequestTimeoutMillis.milliseconds) { gateway.prepare(checkout.product) }
        return when {
            prepared !is PaymentResult.Available -> CommerceResult.Failure(CommerceIssue.UNAVAILABLE)
            prepared.value.offer != offer.store  -> CommerceResult.Failure(CommerceIssue.PRICE_CHANGED)
            session.generation() != owner        -> CommerceResult.Failure(CommerceIssue.SIGN_IN)

            else                                 -> {
                recovery.remember(order, owner)
                val active = StoreSession(order.status.orderId, checkout.binding, ++launchSequence)
                activeStore = active
                launchedOrders.add(active.id)
                val outcome = prepared.value.launch(host, checkout.binding)
                if (outcome != PaymentLaunch.OPENED) activeStore = null
                resolveLaunch(outcome, order.status, active)
            }
        }
    }

    private fun resolveLaunch(
        outcome: PaymentLaunch,
        order: OrderStatus,
        active: StoreSession,
    ): CommerceResult<OrderStatus> = when (outcome) {
        PaymentLaunch.OPENED                                 -> {
            process.launch {
                delay(StoreReturnTimeout.milliseconds)
                if (activeStore?.sequence == active.sequence) {
                    activeStore = null
                    storeReturn.value = StoreReturn(active.id, PaymentLaunch.UNCERTAIN)
                    recovery.restore()
                }
            }
            CommerceResult.Success(order)
        }

        PaymentLaunch.ALREADY_OWNED, PaymentLaunch.UNCERTAIN -> {
            storeReturn.value = StoreReturn(active.id, outcome)
            process.launch { recovery.restore() }
            CommerceResult.Success(order)
        }

        PaymentLaunch.CANCELLED, PaymentLaunch.UNAVAILABLE   -> {
            launchedOrders.remove(active.id)
            val issue = if (outcome == PaymentLaunch.CANCELLED) CommerceIssue.CANCELLED else CommerceIssue.UNAVAILABLE
            CommerceResult.Failure(issue)
        }
    }
}

data class StoreReturn(val id: String, val outcome: PaymentLaunch)

private class StoreSession(val id: String, val binding: PaymentBinding, val sequence: Long)

private class OrderRequest(val owner: Long, val quote: String, val key: String, var uncertain: Boolean = false)

private const val StoreReturnTimeout = 120_000L
internal const val StoreRequestTimeoutMillis = 10_000L
private val uncertainOrderIssues = setOf(CommerceIssue.UNKNOWN_OUTCOME, CommerceIssue.SIGN_IN, CommerceIssue.NETWORK)
