package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class QuestionDto(
    val questionInstanceId: String,
    val questionId: String,
    val index: Int,
    val total: Int,
    val roundIndex: Int,
    val category: String? = null,
    val layout: GameFormatDto,
    val prompt: QuestionPromptDto,
    val interaction: GameFormatDto,
    val options: List<QuestionOptionDto>,
)
