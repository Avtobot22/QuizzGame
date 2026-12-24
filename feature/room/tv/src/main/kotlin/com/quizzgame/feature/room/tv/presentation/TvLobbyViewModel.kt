package com.quizzgame.feature.room.tv.presentation

import androidx.lifecycle.viewModelScope
import com.quizzgame.core.presentation.BaseViewModel
import com.quizzgame.shared.quizentry.domain.entity.QuizEntryResult
import com.quizzgame.shared.quizentry.domain.usecase.LoadQuizEntryUseCase
import com.quizzgame.shared.room.domain.entity.command.RoomCommand
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.entity.session.RoomId
import com.quizzgame.shared.room.domain.entity.session.RoomStreamState
import com.quizzgame.shared.room.domain.entity.session.endReason
import com.quizzgame.shared.room.domain.entity.session.gameStarted
import com.quizzgame.shared.room.domain.entity.session.visibleSnapshot
import com.quizzgame.shared.room.domain.entity.snapshot.RoomPhase
import com.quizzgame.shared.room.domain.usecase.ObserveRoomLobbyUseCase
import com.quizzgame.shared.room.domain.usecase.SendRoomCommandUseCase
import com.quizzgame.shared.room.presentation.RoomLobbyCommandError
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.UUID

@HiltViewModel(assistedFactory = TvLobbyViewModel.Factory::class)
internal class TvLobbyViewModel @AssistedInject constructor(
    @Assisted id: UUID,
    private val observeRoomLobbyUseCase: ObserveRoomLobbyUseCase,
    private val sendRoomCommandUseCase: SendRoomCommandUseCase,
    private val loadQuizEntryUseCase: LoadQuizEntryUseCase,
) : BaseViewModel<TvLobbyState, TvLobbyIntent, Nothing>() {

    private val roomId = RoomId(id)
    private val restarts = MutableStateFlow(0)
    private var startAttempt: RoomCommand.Start? = null
    private var loadedGameId: UUID? = null

    override fun createInitialState() = TvLobbyState()

    override fun handleIntent(intent: TvLobbyIntent) {
        val current = state.value
        if (current.sending || current.exited || current.endReason != null) return
        when (intent) {
            is TvLobbyIntent.Command -> send(intent)
            TvLobbyIntent.Retry -> {
                updateState { it.copy(commandError = null) }
                restarts.value++
            }
            TvLobbyIntent.RetryCommand -> {
                current.commandError?.takeIf { it.failure.uncertain && (current.live || it == current.exitError) }
                    ?.let { send(it.command) }
            }
            TvLobbyIntent.DismissCommandError -> updateState { it.copy(commandError = null) }
        }
    }

    suspend fun observe(): Unit = coroutineScope {
        launch { observeCover() }
        restarts.collectLatest { connect() }
    }

    private suspend fun observeCover() {
        state.map { it.entry?.id }.distinctUntilChanged().collectLatest { id ->
            if (id == null || id == loadedGameId) return@collectLatest
            val entry = (loadQuizEntryUseCase(id.toString()) as? QuizEntryResult.Loaded)?.content
            loadedGameId = id
            updateState { current ->
                if (current.entry?.id == id) current.copy(cover = entry?.cover) else current
            }
        }
    }

    private suspend fun connect() {
        if (state.value.endReason != null) return
        observeRoomLobbyUseCase(roomId).collect { result ->
            when (result) {
                is RoomResult.Failed -> updateState {
                    it.copy(stream = RoomStreamState.Failed(result.failure), commandError = null)
                }
                is RoomResult.Success -> {
                    val lobby = result.value
                    updateState { current ->
                        current.copy(
                            stream = lobby.stream,
                            lastEntry = lobby.stream.visibleSnapshot?.entry ?: current.lastEntry,
                            commandError = when {
                                lobby.stream.endReason != null -> null
                                lobby.stream.gameStarted -> current.exitError
                                lobby.stream.visibleSnapshot?.phase == RoomPhase.LOBBY -> current.commandError
                                else -> current.exitError
                            },
                        )
                    }
                }
            }
        }
    }

    private fun send(intent: TvLobbyIntent.Command) {
        val command = when (intent) {
            is TvLobbyIntent.Start -> startAttempt?.takeIf { it.expectedVersion == intent.expectedVersion }
                ?: RoomCommand.Start(intent.expectedVersion, UUID.randomUUID()).also { startAttempt = it }
            is TvLobbyIntent.Kick -> RoomCommand.Kick(intent.participantId)
            TvLobbyIntent.Close   -> RoomCommand.Close
        }
        updateState { it.copy(pendingCommand = intent, commandError = null) }
        viewModelScope.launch {
            val result = sendRoomCommandUseCase(roomId, command)
            val failure = (result as? RoomResult.Failed)?.failure
            if (intent is TvLobbyIntent.Start && failure?.uncertain != true) startAttempt = null
            updateState { current ->
                val inLobby = !current.gameStarted && current.snapshot?.phase == RoomPhase.LOBBY
                val canShowError = current.endReason == null && (intent == TvLobbyIntent.Close || inLobby)
                current.copy(
                    pendingCommand = null,
                    commandError = failure?.takeIf { canShowError }?.let { RoomLobbyCommandError(intent, it) },
                    exited = intent == TvLobbyIntent.Close && result is RoomResult.Success,
                )
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(id: UUID): TvLobbyViewModel
    }
}
