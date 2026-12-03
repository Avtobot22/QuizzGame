package com.quizzgame.feature.gamemode.tv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quizzgame.core.navigation.effect.NavigationResultEffect
import com.quizzgame.feature.gamemode.tv.navigation.TvGameModeSelectionRoute
import com.quizzgame.feature.gamemode.tv.presentation.GameModeSelectionIntent
import com.quizzgame.feature.gamemode.tv.presentation.GameModeSelectionViewModel
import com.quizzgame.feature.gamemode.tv.presentation.TvModeDestination
import com.quizzgame.feature.gamemode.tv.presentation.TvModeHostIntent
import com.quizzgame.feature.gamemode.tv.presentation.TvModeHostViewModel
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.quizentry.domain.entity.QuizEntryResult

@Composable
fun TvGameModeSelectionScreen(
    route: TvGameModeSelectionRoute,
    onBack: () -> Unit,
    onOffer: (GameModeId, String?, Map<String, String>) -> Unit,
    onSignIn: (GameModeId) -> Boolean,
    onLobby: (String) -> Boolean,
) {
    val model: GameModeSelectionViewModel = hiltViewModel()
    val state by model.state.collectAsStateWithLifecycle()
    LaunchedEffect(route) {
        model.onIntent(GameModeSelectionIntent.Load(route.entryId, route.selectedModeId?.let(GameModeId::parse)))
    }
    val quiz = (state.result as? QuizEntryResult.Loaded)?.content
    val modeTitles = quiz?.modes.orEmpty().associate { it.id.value to it.title }
    val host: TvModeHostViewModel = hiltViewModel()
    val hostState by host.state.collectAsStateWithLifecycle()
    NavigationResultEffect(hostState.destination, { host.onIntent(TvModeHostIntent.Navigated) }) { destination ->
        when (destination) {
            is TvModeDestination.Room -> onLobby(destination.id)
            is TvModeDestination.SignIn -> onSignIn(destination.mode)
            is TvModeDestination.Offer -> {
                onOffer(destination.mode, quiz?.title, modeTitles)
                true
            }
        }
    }
    GameModeSelectionContent(
        state,
        hostState,
        onBack,
        { model.onIntent(GameModeSelectionIntent.Retry) },
        { host.onIntent(TvModeHostIntent.Resume) },
    ) { mode ->
        model.onIntent(GameModeSelectionIntent.Select(mode.id))
        if (mode.access.status.needsOffer) {
            onOffer(mode.id, quiz?.title, modeTitles)
        } else {
            host.onIntent(TvModeHostIntent.Create(route.entryId, mode.id))
        }
    }
}
