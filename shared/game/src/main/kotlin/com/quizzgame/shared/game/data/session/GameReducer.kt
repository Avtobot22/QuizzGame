package com.quizzgame.shared.game.data.session

import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import com.quizzgame.shared.game.domain.entity.OwnAnswer

internal fun reduceGame(previous: GameSnapshot?, incoming: GameSnapshot): ProjectionDecision = when {
    previous == null -> ProjectionDecision.APPLY
    incoming.id != previous.id -> ProjectionDecision.CONFLICT
    incoming.version < previous.version -> ProjectionDecision.STALE
    incoming.version == previous.version -> if (previous == incoming) {
        ProjectionDecision.SAME
    } else {
        ProjectionDecision.CONFLICT
    }
    previous.phase.terminal -> ProjectionDecision.CONFLICT
    !matchesGame(previous, incoming) -> ProjectionDecision.CONFLICT
    !matchesQuestion(previous, incoming) -> ProjectionDecision.CONFLICT
    else -> ProjectionDecision.APPLY
}

private fun matchesGame(previous: GameSnapshot, incoming: GameSnapshot): Boolean {
    val samePlayer = previous.self == null || previous.self.playerId == incoming.self?.playerId
    val sameRules = previous.rules == incoming.rules && previous.modeId == incoming.modeId
    return samePlayer && sameRules && (previous.phaseId != incoming.phaseId || previous.phase == incoming.phase)
}

private fun matchesQuestion(previous: GameSnapshot, incoming: GameSnapshot): Boolean {
    val last = previous.question ?: return true
    val next = incoming.question ?: return true
    if (last.instanceId != next.instanceId) {
        return next.index > last.index ||
            next.index == last.index && previous.phase in UNSCHEDULED
    }
    if (last != next) return false
    if (previous.phase in COMMITTED && incoming.phase in UNSCHEDULED) return false
    if (!sameOpenWindow(previous, incoming)) return false
    val accepted = previous.self?.answer as? OwnAnswer.Accepted
    return accepted == null || accepted == incoming.self?.answer
}

private fun sameOpenWindow(previous: GameSnapshot, incoming: GameSnapshot): Boolean {
    val staysOpen = previous.phase == GamePhase.QUESTION_OPEN && incoming.phase == GamePhase.QUESTION_OPEN
    val sameSchedule = previous.timing.openedAt == incoming.timing.openedAt &&
        previous.timing.deadlineAt == incoming.timing.deadlineAt
    return !staysOpen || sameSchedule && previous.phaseId == incoming.phaseId
}

private val UNSCHEDULED = setOf(GamePhase.PREPARING, GamePhase.COUNTDOWN)
private val COMMITTED = setOf(GamePhase.QUESTION_OPEN, GamePhase.QUESTION_CLOSED, GamePhase.REVEAL)
