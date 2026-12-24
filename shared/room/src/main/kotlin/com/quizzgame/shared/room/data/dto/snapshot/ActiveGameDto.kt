package com.quizzgame.shared.room.data.dto.snapshot

import kotlinx.serialization.Serializable

@Serializable
internal data class ActiveGameDto(
    val status: String,
    val title: String,
    val questionIndex: Int? = null,
    val questionCount: Int? = null,
    val playerCount: Int,
    val reconnectDeadline: String? = null,
    val selfSummary: GameSelfSummaryDto? = null,
)
