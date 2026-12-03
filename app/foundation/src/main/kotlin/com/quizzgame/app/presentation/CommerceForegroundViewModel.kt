package com.quizzgame.app.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quizzgame.shared.commerce.domain.usecase.RefreshCommerceUseCase
import com.quizzgame.shared.commerce.domain.usecase.RestorePurchasesUseCase
import dagger.Lazy
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Обновляет каталог и сверяет покупки, пока приложение находится на переднем плане. */
@HiltViewModel
class CommerceForegroundViewModel @Inject internal constructor(
    private val refreshCommerceUseCase: RefreshCommerceUseCase,
    private val restorePurchasesUseCase: Lazy<RestorePurchasesUseCase>,
) : ViewModel() {
    private var refreshJob: Job? = null

    fun onResumed() {
        if (refreshJob != null) return
        refreshJob = viewModelScope.launch {
            refreshCommerceUseCase()
            restorePurchasesUseCase.get().invoke()
        }
    }

    fun onPaused() {
        refreshJob?.cancel()
        refreshJob = null
    }
}
