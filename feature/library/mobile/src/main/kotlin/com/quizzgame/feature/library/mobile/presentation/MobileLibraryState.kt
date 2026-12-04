package com.quizzgame.feature.library.mobile.presentation

import com.quizzgame.shared.library.domain.entity.LibraryFailure
import com.quizzgame.shared.library.domain.entity.LibraryItem

internal sealed interface MobileLibraryState {
    data object Loading : MobileLibraryState
    data object SignInRequired : MobileLibraryState
    data class Failed(val reason: LibraryFailure) : MobileLibraryState

    data class Content(
        val items: List<LibraryItem>,
        val nextCursor: String? = null,
        val operation: MobileLibraryOperation? = null,
        val problem: LibraryFailure? = null,
        val restored: Boolean = false,
    ) : MobileLibraryState
}

internal enum class MobileLibraryOperation { LOAD_MORE, RESTORE }
