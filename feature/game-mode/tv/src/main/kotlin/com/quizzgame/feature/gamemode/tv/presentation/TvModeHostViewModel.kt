package com.quizzgame.feature.gamemode.tv.presentation

import androidx.lifecycle.viewModelScope
import com.quizzgame.core.presentation.BaseViewModel
import com.quizzgame.core.session.lifecycle.SessionState
import com.quizzgame.core.session.lifecycle.SessionStateReader
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.ModeAccessStatus
import com.quizzgame.shared.catalog.domain.entity.QuizEntry
import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.quizentry.domain.entity.QuizEntryResult
import com.quizzgame.shared.quizentry.domain.usecase.LoadQuizEntryUseCase
import com.quizzgame.shared.room.domain.entity.result.RoomFailureReason
import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.usecase.CreateRoomUseCase
import com.quizzgame.shared.room.domain.usecase.ObserveActiveRoomUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class TvModeHostViewModel @Inject constructor(
    private val loadQuizEntryUseCase: LoadQuizEntryUseCase,
    private val createRoomUseCase: CreateRoomUseCase,
    observeActiveRoomUseCase: ObserveActiveRoomUseCase,
    private val sessions: SessionStateReader,
) : BaseViewModel<TvModeHostState, TvModeHostIntent, Nothing>() {
    override fun createInitialState() = TvModeHostState()

    override fun handleIntent(intent: TvModeHostIntent) {
        when (intent) {
            is TvModeHostIntent.Create -> create(intent.entryId, intent.modeId)
            TvModeHostIntent.Resume -> updateState {
                it.copy(
                    destination = it.activeRoom?.let(TvModeDestination::Room),
                )
            }
            TvModeHostIntent.Navigated -> updateState { it.copy(destination = null) }
        }
    }

    init {
        viewModelScope.launch {
            observeActiveRoomUseCase().collect { result ->
                if (result is RoomResult.Success) updateState { it.copy(activeRoom = result.value?.roomId?.toString()) }
            }
        }
    }

    private fun create(entryId: String, modeId: GameModeId) {
        val current = state.value
        if (current.working || current.activeRoom != null || current.destination != null) return
        updateState { it.copy(working = true, problem = null) }
        viewModelScope.launch {
            val owner = sessions.current()
            when (val fresh = loadQuizEntryUseCase(entryId)) {
                is QuizEntryResult.Failed -> fail(CommerceResult.Failure(CommerceIssue.NETWORK, fresh.failure))
                is QuizEntryResult.Loaded -> continueHost(fresh.content, modeId, owner)
            }
        }
    }

    private suspend fun continueHost(entry: QuizEntry, mode: GameModeId, owner: SessionState) {
        val selected = entry.modes.singleOrNull { it.id == mode && it.available }
        when {
            owner !is SessionState.Ready || sessions.current() != owner ->
                fail(CommerceResult.Failure(CommerceIssue.SIGN_IN))
            !entry.available || selected == null ->
                fail(CommerceResult.Failure(CommerceIssue.UNAVAILABLE))
            selected.access.status.needsOffer -> finish(TvModeDestination.Offer(mode))
            !selected.access.status.allowsHost -> fail(CommerceResult.Failure(CommerceIssue.UNAVAILABLE))
            owner !is SessionState.Authenticated && (
                entry.requiresAuthentication || selected.requiresAuthentication ||
                    selected.access.status != ModeAccessStatus.FREE
                ) -> finish(TvModeDestination.SignIn(mode))
            else -> host(entry.entryId, mode, owner)
        }
    }

    private suspend fun host(entryId: String, modeId: GameModeId, owner: SessionState.Ready) {
        when (val result = createRoomUseCase(entryId, modeId, owner)) {
            is RoomResult.Success -> finish(TvModeDestination.Room(result.value.roomId.toString()))
            is RoomResult.Failed -> when (result.failure.reason) {
                RoomFailureReason.PAYMENT_REQUIRED -> finish(TvModeDestination.Offer(modeId))
                RoomFailureReason.HOST_AUTH_REQUIRED -> finish(TvModeDestination.SignIn(modeId))
                else -> fail(CommerceResult.Failure(CommerceIssue.NETWORK, result.failure.cause))
            }
        }
    }

    private fun finish(destination: TvModeDestination) =
        updateState { it.copy(working = false, destination = destination) }

    private fun fail(problem: CommerceResult.Failure) = updateState { it.copy(working = false, problem = problem) }
}
