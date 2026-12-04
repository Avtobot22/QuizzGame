package com.quizzgame.feature.gamemode.tv.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class TvGameModeSelectionRoute(val entryId: String, val selectedModeId: String? = null) : NavKey
