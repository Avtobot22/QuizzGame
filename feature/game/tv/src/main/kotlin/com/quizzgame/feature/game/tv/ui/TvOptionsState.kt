package com.quizzgame.feature.game.tv.ui

internal data class TvOptionsState(
    val interactive: Boolean,
    val selected: List<String>,
    val correct: Set<String>?,
    val counts: Map<String, Int>,
)
