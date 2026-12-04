package com.quizzgame.shared.commerce.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class RecoveryBindingDto(
    val accountBinding: String,
    val orderBinding: String,
) {
    override fun toString(): String = "RecoveryBindingDto(<redacted>)"
}
