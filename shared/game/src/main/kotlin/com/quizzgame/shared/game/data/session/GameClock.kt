package com.quizzgame.shared.game.data.session

import android.os.SystemClock
import com.quizzgame.shared.game.domain.entity.GameTimeAnchor
import java.time.Instant
import javax.inject.Inject

internal class GameClock(private val elapsedRealtime: () -> Long) {
    @Inject constructor() : this(SystemClock::elapsedRealtime)

    fun now(): Long = elapsedRealtime()

    fun anchor(
        previous: GameTimeAnchor?,
        serverTime: Instant,
        sent: Long,
        received: Long,
    ): GameTimeAnchor? {
        val rtt = received - sent
        val fresh = previous != null && received - previous.monotonicMillis < FRESH_SAMPLE_MS
        val slow = previous != null && rtt / 2 > previous.uncertaintyMillis + RTT_MARGIN_MS
        if (rtt !in 0..MAX_SAMPLE_RTT_MS || fresh && slow) return previous
        return GameTimeAnchor(serverTime.toEpochMilli() + rtt / 2, received, rtt / 2)
    }
}

private const val MAX_SAMPLE_RTT_MS = 5_000L
private const val FRESH_SAMPLE_MS = 60_000L
private const val RTT_MARGIN_MS = 150L
