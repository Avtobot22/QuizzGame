package com.quizzgame.feature.game.tv.ui

import com.quizzgame.shared.game.domain.entity.GameReveal

internal data class TvOptionsState(
    val interactive: Boolean,
    val selected: List<String>,
    val reveal: GameReveal?,
)
