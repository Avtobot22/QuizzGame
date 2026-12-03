package com.quizzgame.feature.commerce.paymentstatus.tv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quizzgame.core.navigation.effect.NavigationResultEffect
import com.quizzgame.feature.commerce.paymentstatus.tv.presentation.TvPaymentStatusDestination
import com.quizzgame.feature.commerce.paymentstatus.tv.presentation.TvPaymentStatusIntent
import com.quizzgame.feature.commerce.paymentstatus.tv.presentation.TvPaymentStatusViewModel

/** Экран серверного статуса одного заказа. */
@Composable
fun TvPaymentStatusScreen(orderId: String, onBack: () -> Unit, onCompleted: (String) -> Unit) {
    val viewModel = hiltViewModel<TvPaymentStatusViewModel, TvPaymentStatusViewModel.Factory>(key = orderId) {
        it.create(orderId)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.onIntent(TvPaymentStatusIntent.Resumed)
        onPauseOrDispose { viewModel.onIntent(TvPaymentStatusIntent.Paused) }
    }
    NavigationResultEffect(
        state.destination,
        { viewModel.onIntent(TvPaymentStatusIntent.NavigationHandled) },
    ) { destination ->
        when (destination) {
            TvPaymentStatusDestination.Back -> onBack()
            is TvPaymentStatusDestination.Modes -> onCompleted(destination.entryId)
        }
        true
    }
    TvPaymentStatusContent(state, viewModel::onIntent, onBack)
}
