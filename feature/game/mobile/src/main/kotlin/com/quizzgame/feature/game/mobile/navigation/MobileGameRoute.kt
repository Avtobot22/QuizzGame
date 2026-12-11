package com.quizzgame.feature.game.mobile.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class MobileGameRoute(val roomId: String, val gameSessionId: String) : NavKey
