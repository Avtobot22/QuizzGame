package com.quizzgame.shared.commerce.data

import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.scenario.CommerceInvalidation
import com.quizzgame.shared.commerce.domain.usecase.LoadEntitlementsUseCase
import com.quizzgame.shared.commerce.domain.usecase.RestorePurchasesUseCase
import com.quizzgame.shared.library.domain.entity.LibraryFailure
import com.quizzgame.shared.library.domain.entity.LibraryItem
import com.quizzgame.shared.library.domain.entity.LibraryPage
import com.quizzgame.shared.library.domain.entity.LibraryResult
import com.quizzgame.shared.library.domain.repository.LibraryRepository
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class CommerceLibraryRepository @Inject constructor(
    private val loadEntitlementsUseCase: LoadEntitlementsUseCase,
    private val restorePurchasesUseCase: RestorePurchasesUseCase,
    invalidation: CommerceInvalidation,
) : LibraryRepository {
    override val changes = invalidation.revision.drop(1).map { Unit }

    override suspend fun load(cursor: String?): LibraryResult<LibraryPage> =
        when (val result = loadEntitlementsUseCase(cursor)) {
            is CommerceResult.Success -> {
                val page = result.value
                val items = page.items.map {
                    LibraryItem(it.id, it.entryId, it.title, it.modeIds, it.access, it.revoked, it.gamePreview)
                }
                LibraryResult.Success(LibraryPage(items, page.page.nextCursor))
            }
            is CommerceResult.Failure -> LibraryResult.Failed(result.toLibraryFailure())
        }

    override suspend fun restore(): LibraryResult<Unit> = when (val result = restorePurchasesUseCase()) {
        is CommerceResult.Success -> LibraryResult.Success(Unit)
        is CommerceResult.Failure -> LibraryResult.Failed(result.toLibraryFailure())
    }
}

private fun CommerceResult.Failure.toLibraryFailure(): LibraryFailure = when (issue) {
    CommerceIssue.SIGN_IN -> LibraryFailure.SignInRequired
    CommerceIssue.CONFLICT, CommerceIssue.INVALID_EVIDENCE -> LibraryFailure.AccountConflict
    CommerceIssue.UNAVAILABLE -> LibraryFailure.Unavailable
    else -> LibraryFailure.Service(failure)
}
