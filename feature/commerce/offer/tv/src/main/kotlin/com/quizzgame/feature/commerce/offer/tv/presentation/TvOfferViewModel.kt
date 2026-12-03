package com.quizzgame.feature.commerce.offer.tv.presentation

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

@HiltViewModel(assistedFactory = TvOfferViewModel.Factory::class)
internal class TvOfferViewModel @AssistedInject constructor(
    @Assisted private val target: CommerceTarget,
    private val loadOffersUseCase: LoadOffersUseCase,
    private val launchCheckoutUseCase: LaunchCheckoutUseCase,
) : BaseViewModel<TvOfferState, TvOfferIntent, Nothing>() {
    private var operation: Job? = null

    init {
        load()
    }

    override fun createInitialState(): TvOfferState = TvOfferState.Loading

    override fun handleIntent(intent: TvOfferIntent) {
        when (intent) {
            TvOfferIntent.Retry -> load()
            TvOfferIntent.OrderOpened -> updateState {
                if (it is TvOfferState.Ready) it.copy(orderId = null) else it
            }
        }
    }

    /** Android передаёт актуальный хост окна только при подтверждении предложения. */
    fun launchCheckout(offer: CommerceOffer, host: PaymentUiHost) {
        val current = state.value as? TvOfferState.Ready ?: return
        if (operation?.isActive == true || offer !in current.offers || current.orderId != null) return
        updateState { current.copy(workingOfferId = offer.id, problem = null) }
        operation = viewModelScope.launch {
            val result = launchCheckoutUseCase(offer, host)
            when (result) {
                is CommerceResult.Success -> updateState { current.copy(orderId = result.value.orderId) }
                is CommerceResult.Failure -> checkoutFailed(current, offer.target, result)
            }
        }
    }

    private fun load() {
        if (operation?.isActive == true) return
        updateState { TvOfferState.Loading }
        operation = viewModelScope.launch { fetch(target) }
    }

    private suspend fun checkoutFailed(
        current: TvOfferState.Ready,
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
                is CommerceResult.Success -> TvOfferState.Ready(
                    result.value.offers,
                    problem = issue,
                    gamePreview = result.value.gamePreview,
                )
                is CommerceResult.Failure -> TvOfferState.Error(result)
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(target: CommerceTarget): TvOfferViewModel
    }
}

private val ReloadOfferIssues = setOf(
    CommerceIssue.PRICE_CHANGED,
    CommerceIssue.QUOTE_EXPIRED,
    CommerceIssue.ALREADY_OWNED,
    CommerceIssue.ENTITLEMENT_CHANGED,
)
