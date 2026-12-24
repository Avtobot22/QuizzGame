package com.quizzgame.feature.game.mobile.presentation

import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.domain.usecase.ObserveGameUseCase
import com.quizzgame.shared.game.domain.usecase.PlayGameInForegroundUseCase
import com.quizzgame.shared.game.presentation.GameActions
import com.quizzgame.shared.game.presentation.GameViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel(assistedFactory = MobileGameViewModel.Factory::class)
internal class MobileGameViewModel @AssistedInject constructor(
    @Assisted game: GameId,
    observeGameUseCase: ObserveGameUseCase,
    playGameInForegroundUseCase: PlayGameInForegroundUseCase,
    actions: GameActions,
) : GameViewModel(game, observeGameUseCase, playGameInForegroundUseCase, actions) {
    @AssistedFactory
    interface Factory {
        fun create(game: GameId): MobileGameViewModel
    }
}
