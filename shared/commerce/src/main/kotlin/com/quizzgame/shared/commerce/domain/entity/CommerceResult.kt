package com.quizzgame.shared.commerce.domain.entity

import com.quizzgame.core.error.failure.AppFailure

sealed interface CommerceResult<out T> {
    data class Success<T>(val value: T) : CommerceResult<T>
    data class Failure(val issue: CommerceIssue, val failure: AppFailure? = null) : CommerceResult<Nothing>
}

enum class CommerceIssue {
    SIGN_IN,
    PAYMENT_REQUIRED,
    PRICE_CHANGED,
    ALREADY_OWNED,
    ORDER_IN_PROGRESS,
    CONFLICT,
    ENTITLEMENT_CHANGED,
    QUOTE_EXPIRED,
    INVALID_EVIDENCE,
    UNAVAILABLE,
    CANCELLED,
    UNKNOWN_OUTCOME,
    NETWORK,
}
