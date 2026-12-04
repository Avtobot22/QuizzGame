package com.quizzgame.shared.library.domain.usecase

import com.quizzgame.shared.library.domain.repository.LibraryRepository
import javax.inject.Inject

class ObserveLibraryChangesUseCase @Inject constructor(private val repository: LibraryRepository) {
    operator fun invoke() = repository.changes
}
