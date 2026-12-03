package com.quizzgame.shared.commerce.domain.usecase

import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.OrderStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class ObserveCommerceOrderUseCase @Inject constructor(private val loadCommerceOrderUseCase: LoadCommerceOrderUseCase) {

    /** Проверяет заказ с ограниченным числом запросов, пока экран подписан на состояние. */
    operator fun invoke(
        orderId: String,
        checkedImmediately: Boolean = false,
    ): Flow<CommerceResult<OrderStatus>> = flow {
        val intervals = if (checkedImmediately) PollIntervals.drop(1) else PollIntervals
        for (interval in intervals) {
            delay(interval.milliseconds)
            val result = loadCommerceOrderUseCase(orderId)
            emit(result)
            if (result !is CommerceResult.Success || !result.value.phase.needsRecovery) break
        }
    }
}

private val PollIntervals = listOf(0L, 2_000L, 5_000L, 10_000L, 20_000L, 20_000L)
