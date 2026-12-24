package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class AnswerAckDto(
    val commandId: String,
    val questionInstanceId: String,
    val status: String,
    val acceptedAt: String,
    val gameVersion: Long,
)
