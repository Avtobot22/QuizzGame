package com.quizzgame.shared.game.data.mapper

import com.quizzgame.core.media.MediaPresentation
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.shared.game.data.dto.GameFormatDto
import com.quizzgame.shared.game.data.dto.QuestionDto
import com.quizzgame.shared.game.data.dto.QuestionMediaDto
import com.quizzgame.shared.game.domain.entity.AnswerInteraction
import com.quizzgame.shared.game.domain.entity.QuestionContent
import com.quizzgame.shared.game.domain.entity.QuestionImage
import com.quizzgame.shared.game.domain.entity.QuestionLayout
import com.quizzgame.shared.game.domain.entity.QuestionOption
import java.net.URI
import java.net.URISyntaxException

internal fun QuestionDto.toDomain(): QuestionContent {
    require(total in 1..MAX_QUESTIONS && index in 1..total && roundIndex in 1..total)
    require(options.size in MIN_OPTIONS..MAX_OPTIONS)
    val layoutKind = layout.toLayout()
    val items = options.mapIndexed { index, item ->
        require(item.id.matches(OPTION_ID) && item.label == ('A' + index).toString())
        val image = item.media?.toImage(item.mediaDescription)
        val text = item.text?.bounded(MAX_OPTION_TEXT)
        require(text != null || image != null)
        QuestionOption(item.id, item.label, text, image)
    }
    require(items.distinctBy(QuestionOption::id).size == items.size)
    val questionImage = prompt.media?.toImage(prompt.mediaDescription)
    val answerType = interaction.toInteraction(items.size)
    layoutKind.validate(questionImage, items, answerType)
    return QuestionContent(
        gameUuid(questionInstanceId), gameUuid(questionId), index, total, roundIndex,
        category?.bounded(MAX_CATEGORY_TEXT), layoutKind, answerType, prompt.text.bounded(MAX_PROMPT_TEXT),
        questionImage, items,
    )
}

private fun GameFormatDto.toLayout(): QuestionLayout {
    if (version != GAME_PROTOCOL) throw UnsupportedGameProtocol()
    return when (kind) {
        "textGrid"     -> QuestionLayout.TEXT_GRID
        "imageHero"    -> QuestionLayout.IMAGE_HERO
        "imageChoices" -> QuestionLayout.IMAGE_CHOICES
        "mediaSplit"   -> QuestionLayout.MEDIA_SPLIT
        "comparison"   -> QuestionLayout.COMPARISON
        "statement"    -> QuestionLayout.STATEMENT
        else           -> throw UnsupportedGameProtocol()
    }
}

private fun GameFormatDto.toInteraction(optionCount: Int): AnswerInteraction {
    if (version != GAME_PROTOCOL) throw UnsupportedGameProtocol()
    return when (kind) {
        "singleChoice" -> {
            require(minSelections == null && maxSelections == null)
            AnswerInteraction.SingleChoice
        }
        "multiChoice" -> {
            val min = requireNotNull(minSelections)
            val max = requireNotNull(maxSelections)
            require(min in 1..max && max <= optionCount)
            AnswerInteraction.MultiChoice(min, max)
        }
        else -> throw UnsupportedGameProtocol()
    }
}

private fun QuestionLayout.validate(
    image: QuestionImage?,
    options: List<QuestionOption>,
    interaction: AnswerInteraction,
) {
    val textOptions = options.all { it.isTextOnly() }
    val supported = when (this) {
        QuestionLayout.TEXT_GRID, QuestionLayout.STATEMENT -> image == null && textOptions
        QuestionLayout.IMAGE_HERO    -> image != null && textOptions
        QuestionLayout.IMAGE_CHOICES -> options.size <= COMPACT_OPTIONS && options.all(QuestionOption::hasImage)
        QuestionLayout.MEDIA_SPLIT   -> image != null && textOptions && options.size <= COMPACT_OPTIONS
        QuestionLayout.COMPARISON    -> image == null && options.size == MIN_OPTIONS
    }
    require(supported)
    validateInteraction(interaction, options.size)
}

private fun QuestionOption.isTextOnly() = text != null && image == null

private fun QuestionOption.hasImage(): Boolean = image != null

private fun QuestionLayout.validateInteraction(interaction: AnswerInteraction, optionCount: Int) {
    if (this == QuestionLayout.STATEMENT) require(optionCount == MIN_OPTIONS)
    if (this !in MULTI_LAYOUTS && interaction != AnswerInteraction.SingleChoice) throw UnsupportedGameProtocol()
}

private fun QuestionMediaDto.toImage(description: String?): QuestionImage {
    require(kind == "remote" && url.length <= MAX_MEDIA_URL)
    val uri = try {
        URI(url)
    } catch (_: URISyntaxException) {
        invalidGame()
    }
    require(uri.scheme == "https" && uri.host != null && uri.userInfo == null && uri.fragment == null)
    return QuestionImage(
        MediaSpec.Remote(url, MediaPresentation(contain = true)),
        requireNotNull(description).bounded(MAX_PROMPT_TEXT),
    )
}

internal fun QuestionContent.validSelection(selection: List<String>): Boolean {
    val range = when (val type = interaction) {
        AnswerInteraction.SingleChoice -> 1..1
        is AnswerInteraction.MultiChoice -> type.minSelections..type.maxSelections
    }
    return selection.size in range && selection.distinct().size == selection.size &&
        selection.all { id -> options.any { it.id == id } }
}

private val OPTION_ID = Regex("[A-Za-z0-9._-]{1,64}")
private val MULTI_LAYOUTS = setOf(QuestionLayout.TEXT_GRID, QuestionLayout.IMAGE_HERO, QuestionLayout.IMAGE_CHOICES)
private const val MIN_OPTIONS = 2
private const val COMPACT_OPTIONS = 4
private const val MAX_OPTIONS = 6
private const val MAX_OPTION_TEXT = 80
private const val MAX_PROMPT_TEXT = 180
private const val MAX_CATEGORY_TEXT = 60
private const val MAX_MEDIA_URL = 2_048
