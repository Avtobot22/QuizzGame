package com.quizzgame.shared.room.domain.entity.snapshot

import java.time.Instant

/** Компактная проекция игры для главного экрана, привязанная к версии комнаты. */
data class RoomGameSummary(
    val status: RoomGameStatus,
    val title: String,
    val questionIndex: Int?,
    val questionCount: Int?,
    val playerCount: Int,
    val reconnectDeadline: Instant?,
    val selfScore: Long?,
    val selfRank: Int?,
)

enum class RoomGameStatus { RUNNING, WAITING_FOR_HOST, FINISHED, ABORTED }
