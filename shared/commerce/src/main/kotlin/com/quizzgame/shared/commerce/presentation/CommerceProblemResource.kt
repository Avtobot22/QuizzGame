package com.quizzgame.shared.commerce.presentation

import com.quizzgame.shared.commerce.R
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue

fun CommerceIssue.messageResource(): Int = when (this) {
    CommerceIssue.SIGN_IN -> R.string.commerce_sign_in_required
    CommerceIssue.PRICE_CHANGED, CommerceIssue.QUOTE_EXPIRED, CommerceIssue.ENTITLEMENT_CHANGED ->
        R.string.commerce_price_changed
    CommerceIssue.ALREADY_OWNED -> R.string.commerce_already_owned
    CommerceIssue.ORDER_IN_PROGRESS -> R.string.commerce_order_in_progress
    CommerceIssue.UNKNOWN_OUTCOME -> R.string.commerce_unknown
    CommerceIssue.UNAVAILABLE -> R.string.commerce_service_unavailable
    CommerceIssue.PAYMENT_REQUIRED -> R.string.commerce_requires_access
    CommerceIssue.CONFLICT, CommerceIssue.INVALID_EVIDENCE -> R.string.commerce_conflict
    CommerceIssue.CANCELLED -> R.string.commerce_cancelled
    CommerceIssue.NETWORK -> R.string.commerce_network
}
