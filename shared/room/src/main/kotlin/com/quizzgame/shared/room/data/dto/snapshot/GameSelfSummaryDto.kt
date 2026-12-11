package com.quizzgame.shared.room.data.dto.snapshot

import kotlinx.serialization.Serializable

@Serializable
internal data class GameSelfSummaryDto(val score: Long, val rank: Int? = null)
