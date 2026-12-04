package com.quizzgame.feature.commerce.paymentstatus.mobile.presentation

import androidx.lifecycle.viewModelScope
import com.quizzgame.core.presentation.BaseViewModel
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.OrderPhase
import com.quizzgame.shared.commerce.domain.entity.OrderStatus
import com.quizzgame.shared.commerce.domain.usecase.CheckCommerceOrderUseCase
import com.quizzgame.shared.commerce.domain.usecase.ObserveCheckoutCancellationUseCase
import com.quizzgame.shared.commerce.domain.usecase.ObserveCommerceOrderUseCase
import com.quizzgame.shared.commerce.domain.usecase.RefreshCommerceUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = MobilePaymentStatusViewModel.Factory::class)
internal class MobilePaymentStatusViewModel @AssistedInject constructor(
    @Assisted private val orderId: String,
    private val observeCommerceOrderUseCase: ObserveCommerceOrderUseCase,
    private val observeCheckoutCancellationUseCase: ObserveCheckoutCancellationUseCase,
    private val checkCommerceOrderUseCase: CheckCommerceOrderUseCase,
    private val refreshCommerceUseCase: RefreshCommerceUseCase,
) : BaseViewModel<MobilePaymentStatusState, MobilePaymentStatusIntent, Nothing>() {
    private var resumed = false
    private var polling: Job? = null
    private var cancellation: Job? = null
    private var check: Job? = null

    override fun createInitialState() = MobilePaymentStatusState()

    override fun handleIntent(intent: MobilePaymentStatusIntent) {
        when (intent) {
            MobilePaymentStatusIntent.Resumed -> resume()
            MobilePaymentStatusIntent.Paused -> pause()
            MobilePaymentStatusIntent.Check -> checkStatus()
            MobilePaymentStatusIntent.OpenModes -> openModes()
            MobilePaymentStatusIntent.NavigationHandled -> updateState { it.copy(destination = null) }
        }
    }

    private fun resume() {
        if (resumed || state.value.destination != null) return
        resumed = true
        cancellation = viewModelScope.launch {
            observeCheckoutCancellationUseCase(orderId).first()
            polling?.cancel()
            check?.cancel()
            updateState { it.copy(checking = false, destination = MobilePaymentStatusDestination.Back) }
        }
        if (state.value.destination == null) startPolling()
    }

    private fun pause() {
        resumed = false
        polling?.cancel()
        cancellation?.cancel()
        check?.cancel()
        updateState { it.copy(checking = false) }
    }

    private fun startPolling(checkedImmediately: Boolean = false) {
        polling = viewModelScope.launch {
            observeCommerceOrderUseCase(orderId, checkedImmediately).collect(::publish)
        }
    }

    private fun checkStatus() {
        if (!resumed || check?.isActive == true || state.value.destination != null) return
        polling?.cancel()
        updateState { it.copy(checking = true) }
        check = viewModelScope.launch {
            val result = checkCommerceOrderUseCase(orderId)
            publish(result)
            updateState { it.copy(checking = false) }
            if ((result as? CommerceResult.Success)?.value?.phase?.needsRecovery == true) {
                startPolling(checkedImmediately = true)
            }
        }
    }

    private fun publish(response: CommerceResult<OrderStatus>) {
        val previous = state.value.response
        updateState { it.copy(response = response) }
        if (response is CommerceResult.Success && !response.value.phase.needsRecovery && previous != response) {
            refreshCommerceUseCase()
        }
    }

    private fun openModes() {
        val order = (state.value.response as? CommerceResult.Success)?.value ?: return
        if (order.phase == OrderPhase.FULFILLED) {
            updateState { it.copy(destination = MobilePaymentStatusDestination.Modes(order.target.entryId)) }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(orderId: String): MobilePaymentStatusViewModel
    }
}
