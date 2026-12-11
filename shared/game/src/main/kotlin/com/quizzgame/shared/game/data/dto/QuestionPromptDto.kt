package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class QuestionPromptDto(
    val text: String,
    val media: QuestionMediaDto? = null,
    val mediaDescription: String? = null,
)
