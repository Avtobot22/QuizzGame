package com.quizzgame.feature.gamemode.tv.presentation

import com.quizzgame.shared.commerce.domain.entity.CommerceResult

internal data class TvModeHostState(
    val activeRoom: String? = null,
    val working: Boolean = false,
    val problem: CommerceResult.Failure? = null,
    val destination: TvModeDestination? = null,
)
