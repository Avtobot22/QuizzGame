package com.quizzgame.feature.commerce.offer.mobile.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class MobileOfferRoute(
    val entryId: String,
    val modeId: String,
    val quizTitle: String? = null,
    val modeTitles: Map<String, String> = emptyMap(),
) : NavKey
