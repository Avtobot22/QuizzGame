package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class GameStandingDto(
    val playerId: String,
    val displayName: String,
    val rank: Int,
    val score: Long,
    val pointsAwarded: Long? = null,
) {
    override fun toString() = "GameStandingDto(<redacted>)"
}
