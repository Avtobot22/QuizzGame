package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class GameSnapshotDto(
    val roomId: String,
    val gameSessionId: String,
    val gameVersion: Long,
    val protocolVersion: Int,
    val modeId: String,
    val rules: GameRulesDto,
    val phase: String,
    val phaseId: String,
    val serverTime: String,
    val openedAt: String? = null,
    val deadlineAt: String? = null,
    val phaseEndsAt: String? = null,
    val advanceAvailableAt: String? = null,
    val question: QuestionDto? = null,
    val answerProgress: AnswerProgressDto? = null,
    val permissions: GamePermissionsDto,
    val self: GameSelfDto? = null,
    val reveal: GameRevealDto? = null,
    val leaderboard: List<GameStandingDto>? = null,
    val result: GameResultDto? = null,
    val hostPresence: HostPresenceDto? = null,
    val waitingForHost: HostWaitDto? = null,
)
