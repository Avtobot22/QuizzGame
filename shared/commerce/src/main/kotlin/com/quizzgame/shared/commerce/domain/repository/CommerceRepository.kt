package com.quizzgame.shared.commerce.domain.repository

import com.quizzgame.core.payment.PaymentEvidence
import com.quizzgame.shared.commerce.domain.entity.CommerceEntitlement
import com.quizzgame.shared.commerce.domain.entity.CommerceOffer
import com.quizzgame.shared.commerce.domain.entity.CommerceOrder
import com.quizzgame.shared.commerce.domain.entity.CommercePage
import com.quizzgame.shared.commerce.domain.entity.CommerceResult
import com.quizzgame.shared.commerce.domain.entity.CommerceTarget
import com.quizzgame.shared.commerce.domain.entity.OfferedProducts

internal interface CommerceRepository {
    suspend fun offers(
        target: CommerceTarget,
        owner: Long?,
    ): CommerceResult<OfferedProducts>

    suspend fun create(offer: CommerceOffer, owner: Long, key: String): CommerceResult<CommerceOrder>
    suspend fun order(id: String, owner: Long): CommerceResult<CommerceOrder>
    suspend fun orders(cursor: String?, owner: Long): CommerceResult<CommercePage<CommerceOrder>>
    suspend fun confirm(id: String, evidence: PaymentEvidence, owner: Long, key: String): CommerceResult<CommerceOrder>
    suspend fun reconcile(evidence: PaymentEvidence, owner: Long, key: String): CommerceResult<CommerceOrder>
    suspend fun entitlements(cursor: String?, owner: Long): CommerceResult<CommercePage<CommerceEntitlement>>
}
