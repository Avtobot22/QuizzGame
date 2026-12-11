package com.quizzgame.shared.game.data.session

import com.quizzgame.shared.game.data.dto.GameRevealDto
import com.quizzgame.shared.game.data.dto.HostWaitDto
import com.quizzgame.shared.game.data.mapper.UnsupportedGameProtocol
import com.quizzgame.shared.game.data.mapper.toDomain
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.domain.entity.InputTopology
import com.quizzgame.shared.room.domain.entity.session.RoomRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class GameContractTest {
    private val fixture = GameFixture()

    @Test
    fun clockTimestampsAndPermissionsAreRequiredForAnOpenQuestion() {
        val dto = fixture.dto
        assertEquals(GamePhase.QUESTION_OPEN, fixture.projection.snapshot.phase)
        assertThrows(IllegalArgumentException::class.java) {
            dto.copy(deadlineAt = null).toDomain(fixture.id, fixture.member, dto.gameVersion)
        }
        assertThrows(IllegalArgumentException::class.java) {
            dto.toDomain(fixture.id, fixture.member, dto.gameVersion + 1)
        }
    }

    @Test
    fun noRevealBeforeServerPhaseAndNoPrivatePhoneProjectionOnHost() {
        val dto = fixture.dto
        val reveal = GameRevealDto(listOf("c"), null, emptyList(), 0)
        assertThrows(IllegalArgumentException::class.java) {
            dto.copy(reveal = reveal).toDomain(fixture.id, fixture.member, null)
        }
        val host = fixture.member.copy(role = RoomRole.HOST)
        assertThrows(IllegalArgumentException::class.java) { dto.toDomain(fixture.id, host, null) }
        val public = dto.copy(self = null, permissions = dto.permissions.copy(canAnswer = false))
        assertFalse(public.toDomain(fixture.id, host, null).snapshot.permissions.canAnswer)
    }

    @Test
    fun turboRemoteRequiresServerPlayerAndAutomaticPacing() {
        val dto = fixture.dto
        val turbo = dto.copy(modeId = "turbo", rules = dto.rules.copy(inputTopology = "tvRemote", pacing = "automatic"))
        val host = fixture.member.copy(role = RoomRole.HOST)
        assertEquals(InputTopology.TV_REMOTE, turbo.toDomain(fixture.id, host, null).snapshot.rules.inputTopology)
        assertThrows(IllegalArgumentException::class.java) {
            turbo.copy(self = null).toDomain(fixture.id, host, null)
        }
    }

    @Test
    fun unknownLayoutFailsAndWaitingForHostNeedsCheckpoint() {
        val dto = fixture.dto
        val question = checkNotNull(dto.question)
        assertThrows(UnsupportedGameProtocol::class.java) {
            dto.copy(question = question.copy(layout = question.layout.copy(kind = "numericEstimate")))
                .toDomain(fixture.id, fixture.member, null)
        }
        val waiting = dto.copy(
            phase = "waitingForHost",
            question = null,
            answerProgress = null,
            self = null,
            permissions = dto.permissions.copy(canAnswer = false),
        )
        assertThrows(IllegalArgumentException::class.java) { waiting.toDomain(fixture.id, fixture.member, null) }
        assertEquals(
            GamePhase.WAITING_FOR_HOST,
            waiting.copy(waitingForHost = HostWaitDto("2026-12-10T08:40:05Z", "preparing"))
                .toDomain(fixture.id, fixture.member, null).snapshot.phase,
        )
    }
}
