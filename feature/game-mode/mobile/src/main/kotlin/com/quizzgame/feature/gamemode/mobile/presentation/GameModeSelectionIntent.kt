package com.quizzgame.feature.gamemode.mobile.presentation

import com.quizzgame.shared.catalog.domain.entity.GameModeId

internal sealed interface GameModeSelectionIntent {
    data class Load(val entryId: String, val initial: GameModeId?) : GameModeSelectionIntent
    data class Select(val mode: GameModeId) : GameModeSelectionIntent
    data object Retry : GameModeSelectionIntent
}
