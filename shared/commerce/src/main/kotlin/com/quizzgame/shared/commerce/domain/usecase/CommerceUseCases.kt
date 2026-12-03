package com.quizzgame.shared.commerce.domain.usecase

import com.quizzgame.shared.commerce.domain.entity.CommerceIssue
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.repository.CommerceRepository
import com.quizzgame.shared.commerce.domain.scenario.CommerceInvalidation
import com.quizzgame.shared.commerce.domain.scenario.CommerceSession
import com.quizzgame.shared.commerce.domain.scenario.PurchaseRecovery
import javax.inject.Inject

class LoadCommerceOrderUseCase @Inject internal constructor(
    private val recovery: PurchaseRecovery,
) {
    suspend operator fun invoke(id: String) = recovery.status(id)
}

class RestorePurchasesUseCase @Inject internal constructor(
    private val recovery: PurchaseRecovery,
) {
    suspend operator fun invoke(): CommerceResult<Unit> = recovery.restore()
}

class RefreshCommerceUseCase @Inject internal constructor(private val invalidation: CommerceInvalidation) {
    operator fun invoke() = invalidation.refresh()
}

internal class LoadEntitlementsUseCase @Inject internal constructor(
    private val repository: CommerceRepository,
    private val session: CommerceSession,
) {
    suspend operator fun invoke(cursor: String?) =
        session.generation()?.let { owner ->
            val result = repository.entitlements(cursor, owner)
            if (owner == session.generation()) result else CommerceResult.Failure(CommerceIssue.SIGN_IN)
        } ?: CommerceResult.Failure(CommerceIssue.SIGN_IN)
}
