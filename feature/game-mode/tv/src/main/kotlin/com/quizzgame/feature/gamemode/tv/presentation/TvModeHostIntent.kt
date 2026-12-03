package com.quizzgame.feature.gamemode.tv.presentation

import com.quizzgame.shared.catalog.domain.entity.GameModeId

internal sealed interface TvModeHostIntent {
    data class Create(val entryId: String, val modeId: GameModeId) : TvModeHostIntent
    data object Resume : TvModeHostIntent
    data object Navigated : TvModeHostIntent
}
