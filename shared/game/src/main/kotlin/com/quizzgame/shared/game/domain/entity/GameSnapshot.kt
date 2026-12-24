package com.quizzgame.shared.game.domain.entity

import com.quizzgame.shared.catalog.domain.entity.GameModeId
import java.time.Instant
import java.util.UUID

data class GameSnapshot(
    val id: GameId,
    val version: Long,
    val modeId: GameModeId,
    val rules: GameRules,
    val phase: GamePhase,
    val phaseId: UUID,
    val timing: GameTiming,
    val question: QuestionContent?,
    val answerProgress: AnswerProgress?,
    val permissions: GamePermissions,
    val self: GameSelf?,
    val reveal: GameReveal?,
    val leaderboard: List<GameStanding>?,
    val result: GameResult?,
    val hostPresence: HostPresence?,
    val waitingForHost: HostWait?,
) {
    val key get() = GamePhaseKey(id, phaseId)
    val leadingScore: Long get() = leaderboard?.maxOfOrNull(GameStanding::score) ?: 0L
    val hasAwards: Boolean get() = leaderboard.orEmpty().any { (it.pointsAwarded ?: 0L) > 0L }
}

/** Фаза, в которой игрок выбрал ответ или ведущий отправил команду. */
data class GamePhaseKey(val game: GameId, val phaseId: UUID)

data class GameTiming(
    val openedAt: Instant?,
    val deadlineAt: Instant?,
    val phaseEndsAt: Instant?,
    val advanceAvailableAt: Instant?,
)

data class AnswerProgress(val answered: Int, val eligible: Int)

data class GamePermissions(
    val canAnswer: Boolean,
    val canAdvance: Boolean,
    val canAbort: Boolean,
    val canReportMediaReady: Boolean,
    val canResume: Boolean,
)

data class HostPresence(val present: Boolean, val reconnectDeadline: Instant?)
data class HostWait(val reconnectDeadline: Instant, val checkpoint: HostCheckpoint)
enum class HostCheckpoint {
    PREPARING,
    LEADERBOARD,
    ROUND_SUMMARY,
}
