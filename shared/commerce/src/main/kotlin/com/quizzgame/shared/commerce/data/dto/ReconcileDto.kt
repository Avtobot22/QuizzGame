package com.quizzgame.shared.commerce.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class ReconcileDto(
    val evidence: EvidenceDto,
    val channel: String,
)
