package com.quizzgame.feature.commerce.paymentstatus.mobile.ui.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.feature.commerce.paymentstatus.mobile.presentation.MobilePaymentStatusState
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.CommerceTarget
import com.quizzgame.shared.commerce.domain.entity.OrderPhase
import com.quizzgame.shared.commerce.domain.entity.OrderStatus

internal class MobilePaymentStatusPreviewProvider : PreviewParameterProvider<MobilePaymentStatusState> {
    override val values: Sequence<MobilePaymentStatusState> = sequence {
        val target = CommerceTarget("quiz", GameModeId.Friends)
        yield(MobilePaymentStatusState())
        yield(MobilePaymentStatusState(checking = true))
        yieldAll(
            OrderPhase.entries.asSequence().map { phase ->
                MobilePaymentStatusState(CommerceResult.Success(OrderStatus("order", target, phase)))
            },
        )
        yield(MobilePaymentStatusState(CommerceResult.Failure(CommerceIssue.NETWORK, AppFailure.InvalidServerData)))
    }
}
