package com.quizzgame.feature.library.tv.presentation

import com.quizzgame.shared.library.domain.entity.LibraryFailure
import com.quizzgame.shared.library.domain.entity.LibraryItem

internal sealed interface TvLibraryState {
    data object Loading : TvLibraryState
    data object SignInRequired : TvLibraryState
    data class Failed(val reason: LibraryFailure) : TvLibraryState

    data class Content(
        val items: List<LibraryItem>,
        val nextCursor: String? = null,
        val operation: TvLibraryOperation? = null,
        val problem: LibraryFailure? = null,
        val restored: Boolean = false,
    ) : TvLibraryState
}

internal enum class TvLibraryOperation { LOAD_MORE, RESTORE, REFRESH }
