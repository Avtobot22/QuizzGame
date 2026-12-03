package com.quizzgame.feature.commerce.paymentstatus.mobile.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quizzgame.core.navigation.effect.NavigationResultEffect
import com.quizzgame.feature.commerce.paymentstatus.mobile.presentation.MobilePaymentStatusDestination
import com.quizzgame.feature.commerce.paymentstatus.mobile.presentation.MobilePaymentStatusIntent
import com.quizzgame.feature.commerce.paymentstatus.mobile.presentation.MobilePaymentStatusViewModel

@Composable
fun MobilePaymentStatusScreen(orderId: String, onBack: () -> Unit, onCompleted: (String) -> Unit) {
    val viewModel = hiltViewModel<MobilePaymentStatusViewModel, MobilePaymentStatusViewModel.Factory>(key = orderId) {
        it.create(orderId)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.onIntent(MobilePaymentStatusIntent.Resumed)
        onPauseOrDispose { viewModel.onIntent(MobilePaymentStatusIntent.Paused) }
    }
    NavigationResultEffect(
        state.destination,
        { viewModel.onIntent(MobilePaymentStatusIntent.NavigationHandled) },
    ) { destination ->
        when (destination) {
            MobilePaymentStatusDestination.Back -> onBack()
            is MobilePaymentStatusDestination.Modes -> onCompleted(destination.entryId)
        }
        true
    }
    MobilePaymentStatusContent(state, viewModel::onIntent, onBack)
}
