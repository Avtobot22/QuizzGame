package com.quizzgame.feature.game.mobile.ui

import com.quizzgame.shared.game.domain.entity.GameReveal
import java.util.UUID

internal data class MobileOptionsState(
    val active: Boolean,
    val chosen: List<String>,
    val reveal: GameReveal?,
    val playerId: UUID?,
)
