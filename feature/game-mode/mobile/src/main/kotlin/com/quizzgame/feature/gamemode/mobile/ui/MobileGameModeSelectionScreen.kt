package com.quizzgame.feature.gamemode.mobile.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quizzgame.feature.gamemode.mobile.navigation.MobileGameModeSelectionRoute
import com.quizzgame.feature.gamemode.mobile.presentation.GameModeSelectionIntent
import com.quizzgame.feature.gamemode.mobile.presentation.GameModeSelectionViewModel
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.quizentry.domain.entity.QuizEntryResult

@Composable
fun MobileGameModeSelectionScreen(
    route: MobileGameModeSelectionRoute,
    onBack: () -> Unit,
    onOffer: (GameModeId, String?, Map<String, String>) -> Unit,
) {
    val model: GameModeSelectionViewModel = hiltViewModel()
    val state by model.state.collectAsStateWithLifecycle()
    LaunchedEffect(route) {
        model.onIntent(GameModeSelectionIntent.Load(route.entryId, route.selectedModeId?.let(GameModeId::parse)))
    }
    val quiz = (state.result as? QuizEntryResult.Loaded)?.content
    val modeTitles = quiz?.modes.orEmpty().associate { it.id.value to it.title }
    GameModeSelectionContent(state, onBack, { model.onIntent(GameModeSelectionIntent.Retry) }) { mode ->
        model.onIntent(GameModeSelectionIntent.Select(mode.id))
        onOffer(mode.id, quiz?.title, modeTitles)
    }
}
