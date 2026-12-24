package com.quizzgame.feature.game.mobile.ui

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import com.quizzgame.shared.game.domain.entity.GameTimeAnchor
import kotlinx.coroutines.delay
import java.time.Instant

@Composable
internal fun rememberRemainingGameTime(anchor: GameTimeAnchor?, deadline: Instant?): State<Long?> =
    produceState(anchor.remainingUntil(deadline), anchor, deadline) {
        value = anchor.remainingUntil(deadline)
        while ((value ?: 0L) > 0L) {
            delay(TIMER_UPDATE_MS)
            value = anchor.remainingUntil(deadline)
        }
    }

private fun GameTimeAnchor?.remainingUntil(deadline: Instant?): Long? =
    deadline?.let { this?.remaining(it, SystemClock.elapsedRealtime()) }

private const val TIMER_UPDATE_MS = 150L
