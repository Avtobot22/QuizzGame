package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class QuestionOptionDto(
    val id: String,
    val label: String,
    val text: String? = null,
    val media: QuestionMediaDto? = null,
    val mediaDescription: String? = null,
)
