package com.quizzgame.shared.library.domain.usecase

import com.quizzgame.shared.library.domain.repository.LibraryRepository
import javax.inject.Inject

class RestoreLibraryUseCase @Inject constructor(private val repository: LibraryRepository) {
    suspend operator fun invoke() = repository.restore()
}
