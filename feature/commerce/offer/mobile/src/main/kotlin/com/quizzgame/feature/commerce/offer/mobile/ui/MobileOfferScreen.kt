package com.quizzgame.feature.commerce.offer.mobile.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quizzgame.core.navigation.effect.NavigationResultEffect
import com.quizzgame.core.payment.PaymentUiHost
import com.quizzgame.feature.commerce.offer.mobile.presentation.MobileOfferIntent
import com.quizzgame.feature.commerce.offer.mobile.presentation.MobileOfferState
import com.quizzgame.feature.commerce.offer.mobile.presentation.MobileOfferViewModel
import com.quizzgame.shared.commerce.domain.entity.CommerceTarget
import java.lang.ref.WeakReference

@Composable
fun MobileOfferScreen(
    target: CommerceTarget,
    onBack: () -> Unit,
    authenticated: Boolean,
    onSignIn: () -> Unit,
    onOrder: (String) -> Boolean,
    quizTitle: String? = null,
    modeTitles: Map<String, String> = emptyMap(),
) {
    val viewModel = hiltViewModel<MobileOfferViewModel, MobileOfferViewModel.Factory>(
        key = "${target.entryId}:${target.modeId.value}",
    ) { it.create(target) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    NavigationResultEffect(
        (state as? MobileOfferState.Ready)?.orderId,
        { viewModel.onIntent(MobileOfferIntent.OrderOpened) },
        onOrder,
    )
    OfferContent(
        state,
        modeName(target.modeId, modeTitles),
        onBack,
        onReload = { viewModel.onIntent(MobileOfferIntent.Retry) },
        onSignIn = onSignIn,
        quizTitle = quizTitle,
        modeTitles = modeTitles,
    ) { offer ->
        if (!authenticated) {
            onSignIn()
            return@OfferContent
        }
        val host = WeakReference(activity)
        viewModel.launchCheckout(
            offer,
            PaymentUiHost {
                host.get()?.takeIf {
                    lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) && !it.isFinishing && !it.isDestroyed
                }
            },
        )
    }
}
