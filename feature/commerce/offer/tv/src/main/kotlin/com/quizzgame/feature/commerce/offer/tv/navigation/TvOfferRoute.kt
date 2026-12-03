package com.quizzgame.feature.commerce.offer.tv.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class TvOfferRoute(
    val entryId: String,
    val modeId: String,
    val quizTitle: String? = null,
    val modeTitles: Map<String, String> = emptyMap(),
) : NavKey
