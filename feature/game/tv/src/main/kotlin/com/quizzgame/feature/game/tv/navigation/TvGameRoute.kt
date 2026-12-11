package com.quizzgame.feature.game.tv.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class TvGameRoute(val roomId: String, val gameSessionId: String) : NavKey
