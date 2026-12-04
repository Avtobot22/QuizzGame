package com.quizzgame.shared.catalog.domain.entity

import com.quizzgame.core.media.MediaSpec
import java.time.Instant

@JvmInline
value class GameModeId(val value: String) {

    init {
        require(Format.matches(value))
    }

    companion object {

        private val Format = Regex("[A-Za-z0-9][A-Za-z0-9_-]{0,127}")
        val Friends = GameModeId("friends")
        val Turbo = GameModeId("turbo")

        fun parse(value: String): GameModeId? = value.takeIf(Format::matches)?.let(::GameModeId)
    }
}

data class GameMode(
    val id: GameModeId,
    val title: String,
    val description: String?,
    val icon: MediaSpec?,
    val available: Boolean,
    val requiresAuthentication: Boolean,
    val access: ModeAccess,
    val offerKinds: Set<OfferKind>,
)

data class ModeAccess(
    val status: ModeAccessStatus,
    val expiresAt: Instant? = null,
    val activateBefore: Instant? = null,
)

enum class ModeAccessStatus {
    FREE,
    PURCHASE_REQUIRED,
    OWNED,
    RENTAL_READY,
    RENTAL_ACTIVE,
    RENTAL_EXPIRED,
    UNAVAILABLE,
    UNKNOWN,
    ;

    val allowsHost: Boolean
        get() = this == FREE || this == OWNED || this == RENTAL_READY || this == RENTAL_ACTIVE

    val needsOffer: Boolean get() = this == PURCHASE_REQUIRED || this == RENTAL_EXPIRED
}
