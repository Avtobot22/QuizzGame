package com.quizzgame.shared.game.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quizzgame.shared.game.domain.entity.ActiveGameState
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.domain.usecase.AbortActiveGameUseCase
import com.quizzgame.shared.game.domain.usecase.ObserveActiveGameUseCase
import com.quizzgame.shared.game.domain.usecase.ReconnectGameUseCase
import com.quizzgame.shared.room.domain.entity.command.RoomCommand
import com.quizzgame.shared.room.domain.entity.result.RoomFailure
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.RoomRole
import com.quizzgame.shared.room.domain.entity.session.RoomSession
import com.quizzgame.shared.room.domain.usecase.SendRoomCommandUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActiveGameBannerViewModel @Inject constructor(
    observeActiveGameUseCase: ObserveActiveGameUseCase,
    private val abortActiveGameUseCase: AbortActiveGameUseCase,
    private val reconnectGameUseCase: ReconnectGameUseCase,
    private val sendRoomCommandUseCase: SendRoomCommandUseCase,
) : ViewModel() {
    val game = observeActiveGameUseCase().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(),
        ActiveGameState.Checking,
    )
    private val mutableExit = MutableStateFlow(ActiveGameExit())
    val exit = mutableExit.asStateFlow()

    fun retry() {
        viewModelScope.launch { reconnectGameUseCase() }
    }

    fun exit(session: RoomSession, abort: GameId? = null) {
        if (exit.value.pending) return
        mutableExit.value = ActiveGameExit(pending = true)
        viewModelScope.launch {
            val command = if (session.role == RoomRole.HOST) RoomCommand.Close else RoomCommand.Leave
            val result = if (abort != null) {
                abortActiveGameUseCase(
                    abort,
                )
            } else {
                sendRoomCommandUseCase(session.roomId, command)
            }
            mutableExit.value = ActiveGameExit(failure = (result as? RoomResult.Failed)?.failure)
        }
    }
}

data class ActiveGameExit(val pending: Boolean = false, val failure: RoomFailure? = null)
