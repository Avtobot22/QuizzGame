package com.quizzgame.shared.library.presentation

import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.ModeAccess
import com.quizzgame.shared.catalog.domain.entity.ModeAccessStatus
import com.quizzgame.shared.library.domain.entity.LibraryItem

enum class LibraryFilter { ALL, OWNED, RENTED }

data class LibraryGame(
    val entryId: String,
    val items: List<LibraryItem>,
) {
    val artwork = items.firstNotNullOfOrNull { it.gamePreview }
    val title = artwork?.title ?: items.firstNotNullOfOrNull { it.title }
    val accessGroups = items.groupBy { it.access to it.revoked }.map { (state, grants) ->
        LibraryAccessGroup(state.first, state.second, grants.flatMap { it.modeIds }.distinct())
    }
}

/** Права с одинаковыми условиями, чтобы перечислять режимы одной строкой. */
data class LibraryAccessGroup(val access: ModeAccess, val revoked: Boolean, val modeIds: List<GameModeId>)

fun List<LibraryItem>.collection(filter: LibraryFilter): List<LibraryGame> = groupBy { it.entryId }
    .mapNotNull { (id, grants) ->
        val matching = when (filter) {
            LibraryFilter.ALL -> grants.filter { it.usable }
            LibraryFilter.OWNED -> grants.filter { it.usable && it.access.status == ModeAccessStatus.OWNED }
            LibraryFilter.RENTED -> grants.filter { it.usable && it.access.status in validRentals }
        }
        matching.takeIf { it.isNotEmpty() }?.let { LibraryGame(id, it) }
    }

fun List<LibraryItem>.hasPurchaseAndRental(): Boolean =
    any { it.usable && it.access.status == ModeAccessStatus.OWNED } &&
        any { it.usable && it.access.status in validRentals }

private val LibraryItem.usable get() = !revoked && access.status.allowsHost
private val validRentals = setOf(ModeAccessStatus.RENTAL_READY, ModeAccessStatus.RENTAL_ACTIVE)
