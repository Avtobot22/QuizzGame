package com.quizzgame.shared.game.domain.entity

import java.time.Instant

data class GameTimeAnchor(val serverUtcMillis: Long, val monotonicMillis: Long, val uncertaintyMillis: Long) {

    fun serverNow(monotonicNow: Long): Long = serverUtcMillis + (monotonicNow - monotonicMillis).coerceAtLeast(0L)

    fun remaining(deadline: Instant, monotonicNow: Long): Long =
        (deadline.toEpochMilli() - serverNow(monotonicNow)).coerceAtLeast(0L)
}
