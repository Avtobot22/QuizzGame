package com.quizzgame.shared.library.domain.entity

import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.GamePreview
import com.quizzgame.shared.catalog.domain.entity.ModeAccess

data class LibraryItem(
    val id: String,
    val entryId: String,
    val title: String?,
    val modeIds: Set<GameModeId>,
    val access: ModeAccess,
    val revoked: Boolean,
    val gamePreview: GamePreview? = null,
)
