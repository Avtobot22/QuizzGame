package com.quizzgame.feature.commerce.paymentstatus.tv.ui.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.feature.commerce.paymentstatus.tv.presentation.TvPaymentStatusState
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.CommerceTarget
import com.quizzgame.shared.commerce.domain.entity.OrderPhase
import com.quizzgame.shared.commerce.domain.entity.OrderStatus

internal class TvPaymentStatusPreviewProvider : PreviewParameterProvider<TvPaymentStatusState> {
    override val values: Sequence<TvPaymentStatusState> = sequence {
        val target = CommerceTarget("quiz", GameModeId.Friends)
        yield(TvPaymentStatusState())
        yield(TvPaymentStatusState(checking = true))
        yieldAll(
            OrderPhase.entries.asSequence().map { phase ->
                TvPaymentStatusState(CommerceResult.Success(OrderStatus("order", target, phase)))
            },
        )
        yield(TvPaymentStatusState(CommerceResult.Failure(CommerceIssue.NETWORK, AppFailure.InvalidServerData)))
    }
}
