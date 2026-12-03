package com.quizzgame.shared.library.domain.usecase

import com.quizzgame.shared.library.domain.repository.LibraryRepository
import javax.inject.Inject

class LoadLibraryUseCase @Inject constructor(private val repository: LibraryRepository) {
    suspend operator fun invoke(cursor: String? = null) = repository.load(cursor)
}
