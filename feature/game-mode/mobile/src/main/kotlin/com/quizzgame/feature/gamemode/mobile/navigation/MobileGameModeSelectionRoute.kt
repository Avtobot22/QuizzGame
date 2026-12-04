package com.quizzgame.feature.gamemode.mobile.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class MobileGameModeSelectionRoute(val entryId: String, val selectedModeId: String? = null) : NavKey
