package com.quizzgame.shared.game.data.session

import com.quizzgame.shared.game.data.dto.GameFormatDto
import com.quizzgame.shared.game.data.dto.QuestionDto
import com.quizzgame.shared.game.data.dto.QuestionMediaDto
import com.quizzgame.shared.game.data.mapper.toDomain
import com.quizzgame.shared.game.data.mapper.validSelection
import com.quizzgame.shared.game.domain.entity.QuestionLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionContractTest {
    private val base = checkNotNull(GameFixture().dto.question)
    private val image = QuestionMediaDto("remote", "https://example.test/fixture.webp")
    private val hero = base.prompt.copy(media = image, mediaDescription = "Пейзаж")
    private val two = base.options.take(2)

    @Test
    fun validatesEachMvpLayout() {
        val variants = listOf(
            QuestionLayout.TEXT_GRID to base,
            QuestionLayout.IMAGE_HERO to base.copy(layout = layout("imageHero"), prompt = hero),
            QuestionLayout.IMAGE_CHOICES to base.copy(
                layout = layout("imageChoices"),
                options = two.map { it.copy(text = null, media = image, mediaDescription = "Горный пейзаж") },
            ),
            QuestionLayout.MEDIA_SPLIT to base.copy(layout = layout("mediaSplit"), prompt = hero),
            QuestionLayout.COMPARISON to base.copy(layout = layout("comparison"), options = two),
            QuestionLayout.STATEMENT to base.copy(layout = layout("statement"), options = two),
        )
        variants.forEach { (expected, dto) -> assertEquals(expected, dto.toDomain().layout) }
    }

    @Test
    fun multiChoiceUsesStableIdsAndRespectsSelectionBounds() {
        val question = base.copy(interaction = GameFormatDto("multiChoice", 1, 2, 2)).toDomain()
        assertTrue(question.validSelection(listOf("b", "c")))
        assertFalse(question.validSelection(listOf("A", "B")))
        assertFalse(question.validSelection(listOf("b", "b")))
        assertFalse(question.validSelection(listOf("b")))
    }

    @Test
    fun contentImageNeedsHttpsAndAnAccessibleDescription() {
        assertInvalid(base.copy(layout = layout("imageHero"), prompt = hero.copy(mediaDescription = null)))
        val insecure = image.copy(url = "http://example.test/fixture.webp")
        assertInvalid(base.copy(layout = layout("imageHero"), prompt = hero.copy(media = insecure)))
    }

    private fun layout(kind: String) = GameFormatDto(kind, 1)

    private fun assertInvalid(question: QuestionDto) {
        assertThrows(IllegalArgumentException::class.java) { question.toDomain() }
    }
}
