package com.quizzgame.feature.commerce.offer.mobile.presentation

import androidx.lifecycle.viewModelScope
import com.quizzgame.core.payment.PaymentUiHost
import com.quizzgame.core.presentation.BaseViewModel
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceOffer
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.CommerceTarget
import com.quizzgame.shared.commerce.domain.usecase.LaunchCheckoutUseCase
import com.quizzgame.shared.commerce.domain.usecase.LoadOffersUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = MobileOfferViewModel.Factory::class)
internal class MobileOfferViewModel @AssistedInject constructor(
    @Assisted private val target: CommerceTarget,
    private val loadOffersUseCase: LoadOffersUseCase,
    private val launchCheckoutUseCase: LaunchCheckoutUseCase,
) : BaseViewModel<MobileOfferState, MobileOfferIntent, Nothing>() {

    private var operation: Job? = null

    init {
        load()
    }

    override fun createInitialState(): MobileOfferState = MobileOfferState.Loading

    override fun handleIntent(intent: MobileOfferIntent) {
        when (intent) {
            MobileOfferIntent.Retry       -> load()
            MobileOfferIntent.OrderOpened -> updateState {
                if (it is MobileOfferState.Ready) it.copy(orderId = null) else it
            }
        }
    }

    fun launchCheckout(offer: CommerceOffer, host: PaymentUiHost) {
        val current = state.value as? MobileOfferState.Ready ?: return
        if (operation?.isActive == true || offer !in current.offers || current.orderId != null) return
        updateState { current.copy(workingOfferId = offer.id, problem = null) }
        operation = viewModelScope.launch {
            when (val result = launchCheckoutUseCase(offer, host)) {
                is CommerceResult.Success -> updateState { current.copy(orderId = result.value.orderId) }
                is CommerceResult.Failure -> checkoutFailed(current, offer.target, result)
            }
        }
    }

    private fun load() {
        if (operation?.isActive == true) return
        updateState { MobileOfferState.Loading }
        operation = viewModelScope.launch { fetch(target) }
    }

    private suspend fun checkoutFailed(
        current: MobileOfferState.Ready,
        target: CommerceTarget,
        result: CommerceResult.Failure,
    ) {
        if (result.issue in ReloadOfferIssues) {
            fetch(target, result)
        } else {
            val problem = result.takeUnless { it.issue == CommerceIssue.CANCELLED }
            updateState { current.copy(problem = problem) }
        }
    }

    private suspend fun fetch(target: CommerceTarget, issue: CommerceResult.Failure? = null) {
        val result = loadOffersUseCase(target)
        updateState {
            when (result) {
                is CommerceResult.Success -> MobileOfferState.Ready(
                    result.value.offers,
                    problem = issue,
                    gamePreview = result.value.gamePreview,
                )

                is CommerceResult.Failure -> MobileOfferState.Error(result)
            }
        }
    }

    @AssistedFactory
    interface Factory {

        fun create(target: CommerceTarget): MobileOfferViewModel
    }
}

private val ReloadOfferIssues = setOf(
    CommerceIssue.PRICE_CHANGED,
    CommerceIssue.QUOTE_EXPIRED,
    CommerceIssue.ALREADY_OWNED,
    CommerceIssue.ENTITLEMENT_CHANGED,
)
