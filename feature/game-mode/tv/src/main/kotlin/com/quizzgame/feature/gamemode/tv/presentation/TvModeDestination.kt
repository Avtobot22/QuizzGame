package com.quizzgame.feature.gamemode.tv.presentation

import com.quizzgame.shared.catalog.domain.entity.GameModeId

internal sealed interface TvModeDestination {
    data class Room(val id: String) : TvModeDestination
    data class SignIn(val mode: GameModeId) : TvModeDestination
    data class Offer(val mode: GameModeId) : TvModeDestination
}
