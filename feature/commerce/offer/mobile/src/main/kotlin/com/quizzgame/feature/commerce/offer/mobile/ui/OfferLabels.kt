package com.quizzgame.feature.commerce.offer.mobile.ui

import androidx.compose.runtime.Composable
import com.quizzgame.core.ui.media.quizzModeTitle
import com.quizzgame.shared.catalog.domain.entity.GameModeId

@Composable
internal fun modeName(id: GameModeId, titles: Map<String, String>): String = quizzModeTitle(id.value, titles[id.value])
