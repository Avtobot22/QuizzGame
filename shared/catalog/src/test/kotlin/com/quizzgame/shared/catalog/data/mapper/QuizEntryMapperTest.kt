package com.quizzgame.shared.catalog.data.mapper

import com.quizzgame.shared.catalog.data.dto.entry.QuizEntryDto
import com.quizzgame.shared.catalog.data.dto.entry.QuizStatsDto
import com.quizzgame.shared.catalog.domain.entity.CommerceStatus
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.ModeAccessStatus
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizEntryMapperTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun fixtureKeepsDetailsAndOnlyProvidesAnActionLabel() {
        val entry = json.decodeFromString<QuizEntryDto>(fixture()).toDomain()
        assertEquals("58e2b5b5-05e6-43f5-1580-8e88ec7130fd", entry.entryId)
        assertEquals(null, entry.questionCount)
        assertEquals("Продолжить", entry.actionTitle)
        assertEquals(CommerceStatus.UNKNOWN, entry.commerce.status)
        assertTrue(entry.modes.isEmpty())
    }

    @Test
    fun commerceAndModesAreDecodedWithTheEntry() {
        val input = fixtureWithProjections(
            commerce = """{"status":"locked","offerKinds":["rent"],"asOf":"2026-11-28T09:00:00Z","extra":true}""",
            modes = """
                [{"modeId":"friends","title":"С друзьями","available":true,"requiresAuthentication":true,
                  "access":{"status":"purchaseRequired"},"offerKinds":["rent"]}]
            """.trimIndent(),
        )
        val entry = json.decodeFromString<QuizEntryDto>(input).toDomain()
        val mode = entry.modes.single()
        assertEquals(CommerceStatus.LOCKED, entry.commerce.status)
        assertEquals(GameModeId.Friends, mode.id)
        assertEquals(ModeAccessStatus.PURCHASE_REQUIRED, mode.access.status)
        assertTrue(mode.requiresAuthentication)
    }

    @Test
    fun nullAndMalformedProjectionsKeepTheRestOfTheEntry() {
        listOf(
            fixtureWithProjections(commerce = "null", modes = "null"),
            fixtureWithProjections(commerce = "[]", modes = "{}"),
            fixtureWithProjections(commerce = """{"status":"free"}""", modes = """[{"modeId":"friends"}]"""),
        ).forEach { input ->
            val entry = json.decodeFromString<QuizEntryDto>(input).toDomain()
            assertEquals("Продолжить", entry.actionTitle)
            assertEquals(CommerceStatus.UNKNOWN, entry.commerce.status)
            assertTrue(entry.modes.isEmpty())
        }
    }

    @Test
    fun invalidRequiredIdentifiersAvailabilityAndStatsAreRejected() {
        listOf(
            fixture().replace("58e2b5b5-05e6-43f5-1580-8e88ec7130fd", "invalid"),
            fixture().replace("\"available\"", "\"unknown\""),
        ).forEach { input ->
            assertThrows(SerializationException::class.java) { json.decodeFromString<QuizEntryDto>(input).toDomain() }
        }
    }

    @Test
    fun negativeOptionalStatsAreRejected() {
        val dto = json.decodeFromString<QuizEntryDto>(fixture()).copy(stats = QuizStatsDto(questionCount = -1))
        assertThrows(SerializationException::class.java) { dto.toDomain() }
    }

    private fun fixture(): String = checkNotNull(javaClass.getResource("/quiz-entry.json")).readText()

    private fun fixtureWithProjections(commerce: String, modes: String): String =
        "${fixture().trimEnd().dropLast(1)},\"commerce\":$commerce,\"modes\":$modes}"
}
