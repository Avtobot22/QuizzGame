package com.quizzgame.shared.game.domain.entity

import com.quizzgame.core.media.MediaSpec
import java.util.UUID

data class QuestionContent(
    val instanceId: UUID,
    val contentId: UUID,
    val index: Int,
    val total: Int,
    val roundIndex: Int,
    val category: String?,
    val layout: QuestionLayout,
    val interaction: AnswerInteraction,
    val prompt: String,
    val image: QuestionImage?,
    val options: List<QuestionOption>,
) {

    val images: List<QuestionImage> get() = listOfNotNull(image) + options.mapNotNull { it.image }
}

enum class QuestionLayout {
    TEXT_GRID,
    IMAGE_HERO,
    IMAGE_CHOICES,
    MEDIA_SPLIT,
    COMPARISON,
    STATEMENT,
}

sealed interface AnswerInteraction {
    data object SingleChoice : AnswerInteraction
    data class MultiChoice(val minSelections: Int, val maxSelections: Int) : AnswerInteraction
}

data class QuestionImage(val media: MediaSpec.Remote, val description: String)

data class QuestionOption(val id: String, val label: String, val text: String?, val image: QuestionImage?)
