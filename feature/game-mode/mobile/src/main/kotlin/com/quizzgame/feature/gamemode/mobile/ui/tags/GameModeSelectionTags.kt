package com.quizzgame.feature.gamemode.mobile.ui.tags

import com.quizzgame.shared.catalog.domain.entity.GameModeId

internal object GameModeSelectionTags {
    const val ROOT = "game_mode_selection"
    const val BACK = "game_mode_back"
    fun action(id: GameModeId) = "game_mode_select_${id.value}"
}
