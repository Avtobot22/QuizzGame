package com.quizzgame.shared.library.domain.repository

import com.quizzgame.shared.library.domain.entity.LibraryPage
import com.quizzgame.shared.library.domain.entity.LibraryResult
import kotlinx.coroutines.flow.Flow

/** Личные права на контент и их обновление для текущего аккаунта. */
interface LibraryRepository {
    val changes: Flow<Unit>

    suspend fun load(cursor: String?): LibraryResult<LibraryPage>

    suspend fun restore(): LibraryResult<Unit>
}
