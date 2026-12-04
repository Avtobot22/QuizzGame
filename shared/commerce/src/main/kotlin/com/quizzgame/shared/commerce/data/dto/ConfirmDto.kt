package com.quizzgame.shared.commerce.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class ConfirmDto(
    val evidence: EvidenceDto,
)
