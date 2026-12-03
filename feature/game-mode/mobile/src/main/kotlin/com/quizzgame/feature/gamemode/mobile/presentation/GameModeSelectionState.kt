package com.quizzgame.feature.gamemode.mobile.presentation

import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.quizentry.domain.entity.QuizEntryResult

internal data class GameModeSelectionState(
    val result: QuizEntryResult? = null,
    val selection: GameModeId? = null,
)
