package com.quizzgame.shared.catalog.data.mapper

import com.quizzgame.shared.catalog.data.dto.commerce.CommerceSummaryDto
import com.quizzgame.shared.catalog.data.dto.commerce.GameModeDto
import com.quizzgame.shared.catalog.data.dto.commerce.ModeAccessDto
import com.quizzgame.shared.catalog.domain.entity.CommerceStatus
import com.quizzgame.shared.catalog.domain.entity.CommerceSummary
import com.quizzgame.shared.catalog.domain.entity.GameMode
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.ModeAccess
import com.quizzgame.shared.catalog.domain.entity.ModeAccessStatus
import com.quizzgame.shared.catalog.domain.entity.OfferKind
import com.quizzgame.shared.catalog.domain.entity.RentalState
import java.time.Instant
import java.time.format.DateTimeParseException

internal fun CommerceSummaryDto?.toCommerceSummary(): CommerceSummary = this?.toSummary() ?: CommerceSummary()

private fun CommerceSummaryDto.toSummary(): CommerceSummary? {
    val commerceStatus = CommerceStatus.entries.firstOrNull { it.name.lowercase() == status }
    val timestamp = asOf.toInstantOrNull()
    val rental = RentalState.entries.firstOrNull { it.name.lowercase() == rentalState }
    val rentalValid = rentalState == null || rental != null &&
        commerceStatus in setOf(CommerceStatus.UNLOCKED, CommerceStatus.PARTIAL)
    return if (commerceStatus != null && timestamp != null && rentalValid) {
        CommerceSummary(commerceStatus, offerKinds.toOfferKinds(), rental, timestamp)
    } else {
        null
    }
}

internal fun List<GameModeDto>?.toGameModes(): List<GameMode> {
    val modes = orEmpty()
    val counts = modes.groupingBy(GameModeDto::modeId).eachCount()
    return modes.filter { counts[it.modeId] == 1 }.mapNotNull(GameModeDto::toGameMode)
}

private fun GameModeDto.toGameMode(): GameMode? {
    val id = GameModeId.parse(modeId) ?: return null
    if (title.isBlank()) return null
    val projectedAccess = if (available) access.toModeAccess() else ModeAccess(ModeAccessStatus.UNAVAILABLE)
    return GameMode(
        id,
        title,
        description,
        icon?.let { runCatching { it.toCatalogMedia() }.getOrNull() },
        available,
        requiresAuthentication,
        projectedAccess,
        offerKinds.toOfferKinds(),
    )
}

fun ModeAccessDto.toModeAccess(): ModeAccess {
    val status = accessStates[status] ?: return ModeAccess(ModeAccessStatus.UNKNOWN)
    val expires = expiresAt?.toInstantOrNull()
    val activates = activateBefore?.toInstantOrNull()
    val datesParse = (expiresAt == null || expires != null) && (activateBefore == null || activates != null)
    val valid = when (status) {
        ModeAccessStatus.RENTAL_READY -> expires == null
        ModeAccessStatus.RENTAL_ACTIVE -> expires != null
        ModeAccessStatus.RENTAL_EXPIRED -> expires != null || activates != null
        else -> expires == null && activates == null
    }
    return if (datesParse && valid) ModeAccess(status, expires, activates) else ModeAccess(ModeAccessStatus.UNKNOWN)
}

private val accessStates = mapOf(
    "free" to ModeAccessStatus.FREE,
    "purchaseRequired" to ModeAccessStatus.PURCHASE_REQUIRED,
    "owned" to ModeAccessStatus.OWNED,
    "rentalReady" to ModeAccessStatus.RENTAL_READY,
    "rentalActive" to ModeAccessStatus.RENTAL_ACTIVE,
    "rentalExpired" to ModeAccessStatus.RENTAL_EXPIRED,
    "unavailable" to ModeAccessStatus.UNAVAILABLE,
)

private fun List<String>.toOfferKinds(): Set<OfferKind> =
    OfferKind.entries.filterTo(mutableSetOf()) { it.wireId in this }

private fun String.toInstantOrNull(): Instant? = try {
    Instant.parse(this)
} catch (_: DateTimeParseException) {
    null
}
