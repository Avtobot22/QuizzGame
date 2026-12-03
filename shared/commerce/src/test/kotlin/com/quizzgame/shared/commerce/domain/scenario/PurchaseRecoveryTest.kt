package com.quizzgame.shared.commerce.domain.scenario

import com.quizzgame.core.payment.PaymentBinding
import com.quizzgame.core.payment.PaymentEvidence
import com.quizzgame.core.payment.PaymentGateway
import com.quizzgame.core.payment.PaymentProduct
import com.quizzgame.core.payment.PaymentResult
import com.quizzgame.core.payment.PaymentUpdate
import com.quizzgame.core.payment.StoreOffer
import com.quizzgame.core.payment.StorePrice
import com.quizzgame.core.session.lifecycle.SessionState
import com.quizzgame.core.session.lifecycle.SessionStateReader
import com.quizzgame.shared.catalog.domain.entity.CursorPageInfo
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.OfferKind
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceOffer
import com.quizzgame.shared.commerce.domain.entity.CommerceOrder
import com.quizzgame.shared.commerce.domain.entity.CommercePage
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.CommerceTarget
import com.quizzgame.shared.commerce.domain.entity.OrderPhase
import com.quizzgame.shared.commerce.domain.entity.OrderStatus
import com.quizzgame.shared.commerce.domain.repository.CommerceRepository
import com.quizzgame.shared.commerce.domain.usecase.LoadCommerceOrderUseCase
import com.quizzgame.shared.commerce.domain.usecase.ObserveCommerceOrderUseCase
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class PurchaseRecoveryTest {
    @Test
    fun pendingUpdatesDontInvalidateAndDuplicateFulfillmentIsIdempotent() = runTest {
        val fixture = Fixture()
        fixture.recovery.remember(fixture.repository.order, 1)
        fixture.recovery.accept(listOf(receipt(pending = true)))
        assertEquals(0L, fixture.invalidation.revision.value)

        fixture.recovery.accept(listOf(receipt(pending = false)))
        fixture.recovery.accept(listOf(receipt(pending = false)))
        assertEquals(listOf(true, false), fixture.repository.confirmed)
        assertEquals(1L, fixture.invalidation.revision.value)
    }

    @Test
    fun callbackForPreviousOwnerDoesNotDispatchReceipt() = runTest {
        val fixture = Fixture()
        fixture.recovery.remember(fixture.repository.order, 1)
        fixture.owner = 2
        fixture.recovery.accept(listOf(receipt(pending = false)))
        assertEquals(emptyList<Boolean>(), fixture.repository.confirmed)
    }

    @Test
    fun newProcessReconcilesOnlyBindingsFromAccountOrderHistory() = runTest {
        val fixture = Fixture()
        fixture.gateway.purchases = listOf(
            receipt(false),
            PaymentEvidence(
                Provider, "wrong-account-token", PaymentBinding("different", "order"), false,
            ),
        )
        assertEquals(CommerceResult.Success(Unit), fixture.recovery.restore())
        assertEquals(listOf(false), fixture.repository.confirmed)
        assertEquals(1L, fixture.invalidation.revision.value)
    }

    @Test
    fun emptyStoreDoesNotLoadOrdersOrInvalidateTheCatalog() = runTest {
        val fixture = Fixture()

        assertEquals(CommerceResult.Success(Unit), fixture.recovery.restore())

        assertEquals(0, fixture.repository.orderPages)
        assertEquals(0L, fixture.invalidation.revision.value)
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun cancellationWhileCreatingAnOrderKeepsItsIdempotencyKey() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val fixture = Fixture()
            val checkout = fixture.checkout()
            val selected = offer(fixture.repository.order.status.target)
            fixture.repository.onCreate = { awaitCancellation() }
            val creating = launch(start = CoroutineStart.UNDISPATCHED) { checkout.launch(selected) { null } }
            creating.cancelAndJoin()

            fixture.repository.onCreate = { CommerceResult.Success(fixture.repository.order) }
            val otherQuote = checkout.launch(selected.copy(quoteId = "other-quote")) { null }
            assertEquals(CommerceResult.Failure(CommerceIssue.UNKNOWN_OUTCOME), otherQuote)
            assertEquals(CommerceResult.Success(fixture.repository.order.status), checkout.launch(selected) { null })
            assertEquals(2, fixture.repository.createKeys.size)
            assertEquals(1, fixture.repository.createKeys.distinct().size)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun orderPollingStopsAtServerFulfillment() = runTest {
        val fixture = Fixture()
        fixture.repository.statuses.addAll(listOf(OrderPhase.PENDING, OrderPhase.FULFILLED, OrderPhase.PENDING))
        val observeCommerceOrderUseCase = ObserveCommerceOrderUseCase(LoadCommerceOrderUseCase(fixture.recovery))

        val responses = observeCommerceOrderUseCase("order").toList()
        val statuses = responses.map { (it as CommerceResult.Success).value.phase }

        assertEquals(listOf(OrderPhase.PENDING, OrderPhase.FULFILLED), statuses)
        assertEquals(listOf(OrderPhase.PENDING), fixture.repository.statuses.toList())
    }

    private class Fixture {
        var owner = 1L
        val invalidation = CommerceInvalidation()
        val repository = FakeRepository()
        val gateway = FakeGateway()
        private val session = CommerceSession(SessionStateReader { SessionState.Authenticated(owner) })
        val recovery = PurchaseRecovery(gateway, repository, session, invalidation)

        fun checkout() = CheckoutCoordinator(gateway, repository, session, recovery)
    }

    private class FakeGateway : PaymentGateway {
        override val provider: String = Provider
        override val updates = emptyFlow<PaymentUpdate>()
        var purchases = emptyList<PaymentEvidence>()
        override suspend fun queryPurchases() = PaymentResult.Available(purchases)
        override suspend fun resolveOffers(products: Set<PaymentProduct>): Nothing = error("Not used")
        override suspend fun prepare(product: PaymentProduct): Nothing = error("Not used")
    }

    private class FakeRepository : CommerceRepository {
        var orderPages = 0
        val confirmed = mutableListOf<Boolean>()
        val createKeys = mutableListOf<String>()
        var onCreate: suspend () -> CommerceResult<CommerceOrder> = { error("Not used") }
        val statuses = ArrayDeque<OrderPhase>()
        val order = CommerceOrder(
            OrderStatus("order", CommerceTarget("entry", GameModeId.Friends), OrderPhase.PENDING),
            "offer",
            null,
            Binding,
        )

        override suspend fun order(id: String, owner: Long): CommerceResult<CommerceOrder> {
            val phase = statuses.removeFirstOrNull() ?: return CommerceResult.Success(order)
            return CommerceResult.Success(CommerceOrder(order.status.copy(phase = phase), order.offerId, null, Binding))
        }
        override suspend fun orders(cursor: String?, owner: Long): CommerceResult<CommercePage<CommerceOrder>> {
            orderPages++
            return CommerceResult.Success(CommercePage(listOf(order), CursorPageInfo(false, null)))
        }
        override suspend fun offers(target: CommerceTarget, owner: Long?): Nothing = error("Not used")
        override suspend fun create(offer: CommerceOffer, owner: Long, key: String): CommerceResult<CommerceOrder> {
            createKeys.add(key)
            return onCreate()
        }
        override suspend fun entitlements(cursor: String?, owner: Long): Nothing = error("Not used")

        override suspend fun confirm(id: String, evidence: PaymentEvidence, owner: Long, key: String) =
            record(evidence)

        override suspend fun reconcile(evidence: PaymentEvidence, owner: Long, key: String) =
            record(evidence)

        private fun record(evidence: PaymentEvidence): CommerceResult<CommerceOrder> {
            confirmed.add(evidence.pending)
            val state = if (evidence.pending) OrderPhase.PENDING else OrderPhase.FULFILLED
            return CommerceResult.Success(CommerceOrder(order.status.copy(phase = state), "offer", null, Binding))
        }
    }
}

private val Binding = PaymentBinding("account", "order")
private const val Provider = "googlePlay"
private fun receipt(pending: Boolean) = PaymentEvidence(Provider, "mock-receipt", Binding, pending)

private fun offer(target: CommerceTarget) = CommerceOffer(
    id = "offer",
    kind = OfferKind.BUY,
    target = target,
    coveredModes = setOf(target.modeId),
    rental = null,
    quoteId = "quote",
    quoteExpiresAt = Instant.MAX,
    store = StoreOffer(PaymentProduct("product", "option"), StorePrice("$1", "USD", 1_000_000), rental = null),
)
