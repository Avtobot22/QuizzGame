package com.quizzgame.shared.commerce.data.mapper

import com.quizzgame.core.error.classification.DefaultErrorClassifier
import com.quizzgame.core.error.classification.classifyApiUnavailable
import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.core.network.api.ApiCallResult
import com.quizzgame.core.network.result.NetworkFailure
import com.quizzgame.core.network.result.NetworkResult
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import java.time.DateTimeException

internal inline fun <T, R> ApiCallResult<T>.mapCommerce(
    writing: Boolean = false,
    transform: (T) -> R,
): CommerceResult<R> = when (this) {
    is ApiCallResult.Unavailable -> transportFailure(writing, classifyApiUnavailable(reason))
    ApiCallResult.Closed -> transportFailure(writing, AppFailure.OperationInterrupted)
    is ApiCallResult.Executed -> when (val response = result) {
        is NetworkResult.Success -> try {
            CommerceResult.Success(transform(response.value))
        } catch (_: IllegalArgumentException) {
            transportFailure(writing, AppFailure.InvalidServerData)
        } catch (_: DateTimeException) {
            transportFailure(writing, AppFailure.InvalidServerData)
        }
        is NetworkResult.Failure -> response.reason.toCommerceFailure(writing)
    }
}

internal fun NetworkFailure.toCommerceFailure(writing: Boolean): CommerceResult.Failure {
    val failure = DefaultErrorClassifier().fromNetwork(this)
    val issue = when (this) {
        NetworkFailure.AuthenticationRequired, NetworkFailure.SessionRevoked -> CommerceIssue.SIGN_IN
        is NetworkFailure.Http -> commerceReasons[backend?.reasonCode] ?: when (status) {
            HTTP_UNAUTHORIZED -> CommerceIssue.SIGN_IN
            HTTP_PAYMENT_REQUIRED -> CommerceIssue.PAYMENT_REQUIRED
            HTTP_FORBIDDEN -> CommerceIssue.CONFLICT
            in HttpServerErrors, HTTP_TIMEOUT -> if (writing) CommerceIssue.UNKNOWN_OUTCOME else CommerceIssue.NETWORK
            else -> CommerceIssue.NETWORK
        }
        else -> if (writing) CommerceIssue.UNKNOWN_OUTCOME else CommerceIssue.NETWORK
    }
    return CommerceResult.Failure(issue, failure)
}

internal fun transportFailure(writing: Boolean, failure: AppFailure) = CommerceResult.Failure(
    if (writing) CommerceIssue.UNKNOWN_OUTCOME else CommerceIssue.NETWORK,
    failure,
)

private val commerceReasons = mapOf(
    24001 to CommerceIssue.PAYMENT_REQUIRED,
    24002 to CommerceIssue.PRICE_CHANGED,
    24003 to CommerceIssue.ALREADY_OWNED,
    24004 to CommerceIssue.ORDER_IN_PROGRESS,
    24005 to CommerceIssue.CONFLICT,
    24006 to CommerceIssue.ENTITLEMENT_CHANGED,
    24007 to CommerceIssue.QUOTE_EXPIRED,
    24008 to CommerceIssue.INVALID_EVIDENCE,
    24009 to CommerceIssue.UNAVAILABLE,
)

private const val HTTP_UNAUTHORIZED = 401
private const val HTTP_PAYMENT_REQUIRED = 402
private const val HTTP_FORBIDDEN = 403
private const val HTTP_TIMEOUT = 408
private val HttpServerErrors = 500..599
