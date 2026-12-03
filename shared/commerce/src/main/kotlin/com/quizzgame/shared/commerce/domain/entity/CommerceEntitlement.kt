package com.quizzgame.shared.commerce.domain.entity

import com.quizzgame.shared.catalog.domain.entity.CursorPageInfo
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.GamePreview
import com.quizzgame.shared.catalog.domain.entity.ModeAccess
import java.time.Instant

data class CommerceEntitlement(
    val id: String,
    val entryId: String,
    val modeIds: Set<GameModeId>,
    val access: ModeAccess,
    val revoked: Boolean,
    val grantedAt: Instant,
    val title: String?,
    val gamePreview: GamePreview? = null,
)

data class CommercePage<T>(val items: List<T>, val page: CursorPageInfo)
