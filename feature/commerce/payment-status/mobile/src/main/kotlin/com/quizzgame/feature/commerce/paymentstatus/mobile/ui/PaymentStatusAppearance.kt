package com.quizzgame.feature.commerce.paymentstatus.mobile.ui

import androidx.annotation.StringRes
import com.quizzgame.core.ui.status.QuizzNoticeTone
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.feature.commerce.paymentstatus.mobile.R
import com.quizzgame.shared.commerce.domain.entity.OrderPhase
import com.quizzgame.shared.commerce.R as CommerceR

internal data class PaymentStatusAppearance(
    @StringRes val title: Int,
    @StringRes val description: Int,
    val icon: QuizzStatusIcon,
    val tone: QuizzNoticeTone = QuizzNoticeTone.INFORMATION,
)

internal fun OrderPhase?.statusAppearance(): PaymentStatusAppearance = when (this) {
    null, OrderPhase.VERIFYING -> PaymentStatusAppearance(
        R.string.commerce_verifying,
        R.string.commerce_verifying_description,
        QuizzStatusIcon.SYNC,
    )
    OrderPhase.PENDING -> PaymentStatusAppearance(
        R.string.commerce_pending,
        R.string.commerce_pending_description,
        QuizzStatusIcon.CLOCK,
    )
    OrderPhase.REQUIRES_ACTION -> PaymentStatusAppearance(
        R.string.commerce_action_required,
        R.string.commerce_action_required_description,
        QuizzStatusIcon.CLOCK,
    )
    OrderPhase.FULFILLED -> PaymentStatusAppearance(
        R.string.commerce_open,
        R.string.commerce_open_description,
        QuizzStatusIcon.CHECK,
    )
    OrderPhase.CANCELLED -> PaymentStatusAppearance(
        CommerceR.string.commerce_cancelled,
        R.string.commerce_failed_description,
        QuizzStatusIcon.EXIT,
        QuizzNoticeTone.NEUTRAL,
    )
    OrderPhase.REFUNDED, OrderPhase.REVOKED -> PaymentStatusAppearance(
        R.string.commerce_revoked,
        R.string.commerce_revoked_description,
        QuizzStatusIcon.GENERIC,
        QuizzNoticeTone.ERROR,
    )
    OrderPhase.FAILED, OrderPhase.EXPIRED -> PaymentStatusAppearance(
        R.string.commerce_failed,
        R.string.commerce_failed_description,
        QuizzStatusIcon.GENERIC,
        QuizzNoticeTone.ERROR,
    )
}
