package com.quizzgame.shared.commerce.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class TermsDto(
    val durationSeconds: Long? = null,
    val activation: String? = null,
    val activateBefore: String? = null,
)
