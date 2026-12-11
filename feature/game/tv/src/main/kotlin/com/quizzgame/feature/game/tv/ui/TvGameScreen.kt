package com.quizzgame.feature.game.tv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.quizzgame.feature.game.tv.navigation.TvGameRoute
import com.quizzgame.feature.game.tv.presentation.TvGameViewModel
import com.quizzgame.shared.game.domain.entity.GameId

@Composable
fun TvGameScreen(route: TvGameRoute, onHome: () -> Unit) {
    val game = GameId.parse(route.roomId, route.gameSessionId)
    if (game == null) {
        LaunchedEffect(route) { onHome() }
        return
    }
    val viewModel = hiltViewModel<TvGameViewModel, TvGameViewModel.Factory>(key = route.gameSessionId) {
        it.create(game)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(viewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { viewModel.whilePlaying() }
    }
    LaunchedEffect(state.exited) { if (state.exited) onHome() }
    TvGameContent(state, onHome, viewModel::onIntent)
}
