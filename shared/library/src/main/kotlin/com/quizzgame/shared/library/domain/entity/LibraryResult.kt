package com.quizzgame.shared.library.domain.entity

import com.quizzgame.core.error.failure.AppFailure

sealed interface LibraryResult<out T> {
    data class Success<T>(val value: T) : LibraryResult<T>
    data class Failed(val reason: LibraryFailure) : LibraryResult<Nothing>
}

sealed interface LibraryFailure {
    data object SignInRequired : LibraryFailure
    data object Unavailable : LibraryFailure
    data object AccountConflict : LibraryFailure
    data class Service(val cause: AppFailure?) : LibraryFailure
}
