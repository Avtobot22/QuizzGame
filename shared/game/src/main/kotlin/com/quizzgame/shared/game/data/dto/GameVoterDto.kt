package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class GameVoterDto(val playerId: String, val displayName: String) {
    override fun toString() = "GameVoterDto(<redacted>)"
}
