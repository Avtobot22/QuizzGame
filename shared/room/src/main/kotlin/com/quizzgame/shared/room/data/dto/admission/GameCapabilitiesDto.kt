package com.quizzgame.shared.room.data.dto.admission

import kotlinx.serialization.Serializable

@Serializable
internal data class GameCapabilitiesDto(
    val gameProtocolVersion: Int,
    val layouts: Map<String, Int>,
    val interactions: Map<String, Int>,
    val input: List<String>,
)

internal fun gameCapabilities(host: Boolean) = GameCapabilitiesDto(
    gameProtocolVersion = 1,
    layouts = listOf("textGrid", "imageHero", "imageChoices", "mediaSplit", "comparison", "statement")
        .associateWith { 1 },
    interactions = mapOf("singleChoice" to 1, "multiChoice" to 1),
    input = if (host) listOf("display", "tvRemote") else listOf("touch"),
)
