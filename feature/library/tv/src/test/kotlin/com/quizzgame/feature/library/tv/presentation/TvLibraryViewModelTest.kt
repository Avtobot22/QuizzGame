package com.quizzgame.feature.library.tv.presentation

import androidx.lifecycle.viewModelScope
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.ModeAccess
import com.quizzgame.shared.catalog.domain.entity.ModeAccessStatus
import com.quizzgame.shared.library.domain.entity.LibraryFailure
import com.quizzgame.shared.library.domain.entity.LibraryItem
import com.quizzgame.shared.library.domain.entity.LibraryPage
import com.quizzgame.shared.library.domain.entity.LibraryResult
import com.quizzgame.shared.library.domain.repository.LibraryRepository
import com.quizzgame.shared.library.domain.usecase.LoadLibraryUseCase
import com.quizzgame.shared.library.domain.usecase.ObserveLibraryChangesUseCase
import com.quizzgame.shared.library.domain.usecase.RestoreLibraryUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TvLibraryViewModelTest {
    @Test
    fun restoreRetainsContentUntilBackendReturnsUpdatedLibrary() = runTest {
        val repository = FakeLibraryRepository()
        val viewModel = createViewModel(repository)
        try {
            runCurrent()
            val before = viewModel.state.value as TvLibraryState.Content
            viewModel.onIntent(TvLibraryIntent.RESTORE)
            runCurrent()
            val restoring = viewModel.state.value as TvLibraryState.Content
            assertEquals(before.items, restoring.items)
            assertEquals(TvLibraryOperation.RESTORE, restoring.operation)

            repository.items = listOf(Item, Item.copy(id = "second"))
            repository.restored.complete(LibraryResult.Success(Unit))
            runCurrent()
            val result = viewModel.state.value as TvLibraryState.Content
            assertTrue(result.restored)
            assertEquals(listOf("first", "second"), result.items.map { it.id })
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun accountAccessLossClearsThePreviousLibrary() = runTest {
        val repository = FakeLibraryRepository()
        val viewModel = createViewModel(repository)
        try {
            runCurrent()
            assertTrue(viewModel.state.value is TvLibraryState.Content)

            repository.signedIn = false
            repository.changes.emit(Unit)
            runCurrent()
            assertEquals(TvLibraryState.SignInRequired, viewModel.state.value)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun manualRefreshKeepsTheCollectionWhenLoadingFails() = runTest {
        val repository = FakeLibraryRepository()
        val viewModel = createViewModel(repository)
        try {
            runCurrent()
            val response = CompletableDeferred<LibraryResult<LibraryPage>>()
            repository.nextLoad = response
            viewModel.onIntent(TvLibraryIntent.RELOAD)
            runCurrent()
            val refreshing = viewModel.state.value as TvLibraryState.Content
            assertEquals(TvLibraryOperation.REFRESH, refreshing.operation)
            assertEquals(listOf(Item), refreshing.items)

            response.complete(LibraryResult.Failed(LibraryFailure.Unavailable))
            runCurrent()
            val result = viewModel.state.value as TvLibraryState.Content
            assertEquals(listOf(Item), result.items)
            assertEquals(LibraryFailure.Unavailable, result.problem)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.createViewModel(repository: LibraryRepository): TvLibraryViewModel {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        return TvLibraryViewModel(
            LoadLibraryUseCase(repository),
            RestoreLibraryUseCase(repository),
            ObserveLibraryChangesUseCase(repository),
        )
    }

    private class FakeLibraryRepository : LibraryRepository {
        override val changes = MutableSharedFlow<Unit>()
        var signedIn = true
        var items = listOf(Item)
        var nextLoad: CompletableDeferred<LibraryResult<LibraryPage>>? = null
        val restored = CompletableDeferred<LibraryResult<Unit>>()

        override suspend fun load(cursor: String?): LibraryResult<LibraryPage> = if (signedIn) {
            nextLoad?.await() ?: LibraryResult.Success(LibraryPage(items, null))
        } else {
            LibraryResult.Failed(LibraryFailure.SignInRequired)
        }

        override suspend fun restore(): LibraryResult<Unit> = restored.await()
    }
}

private val Item = LibraryItem(
    "first",
    "quiz",
    "Космос",
    setOf(GameModeId.Friends),
    ModeAccess(ModeAccessStatus.OWNED),
    false,
)
