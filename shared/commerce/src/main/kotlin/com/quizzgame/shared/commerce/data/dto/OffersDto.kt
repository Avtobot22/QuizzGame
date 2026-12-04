package com.quizzgame.shared.commerce.data.dto

import com.quizzgame.shared.catalog.data.dto.commerce.ModeAccessDto
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
internal data class OffersDto(
    val entryId: String,
    val modeId: String,
    val access: ModeAccessDto,
    val serverTime: String,
    val offers: List<OfferDto>,
    val gamePreview: JsonElement? = null,
)
