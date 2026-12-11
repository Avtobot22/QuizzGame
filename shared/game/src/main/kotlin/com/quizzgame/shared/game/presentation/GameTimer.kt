package com.quizzgame.shared.game.presentation

import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import java.time.Duration
import java.time.Instant

val GameSnapshot.timerDeadline: Instant?
    get() = when (phase) {
        GamePhase.QUESTION_OPEN -> timing.deadlineAt
        GamePhase.WAITING_FOR_HOST -> waitingForHost?.reconnectDeadline
        else -> timing.phaseEndsAt
    }

fun GameSnapshot.answerTimeFraction(remaining: Long): Float? {
    if (phase != GamePhase.QUESTION_OPEN) return null
    val start = timing.openedAt ?: return null
    val end = timing.deadlineAt ?: return null
    val duration = Duration.between(start, end).toMillis()
    if (duration <= 0L) return null
    return (remaining.toFloat() / duration).coerceIn(0f, 1f)
}

fun remainingGameSeconds(remaining: Long): Int =
    (remaining / MILLIS_PER_SECOND + if (remaining % MILLIS_PER_SECOND == 0L) 0 else 1)
        .coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

private const val MILLIS_PER_SECOND = 1_000L
