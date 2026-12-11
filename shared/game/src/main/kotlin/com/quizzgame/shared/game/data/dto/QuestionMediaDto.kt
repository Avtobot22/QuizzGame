package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class QuestionMediaDto(
    val kind: String,
    val url: String,
)
