package com.quizzgame.shared.game.data.session

import com.quizzgame.shared.game.data.dto.AnswerOutcomeDto
import com.quizzgame.shared.game.data.dto.DistributionDto
import com.quizzgame.shared.game.data.dto.GameAnswerDto
import com.quizzgame.shared.game.data.dto.GameRevealDto
import com.quizzgame.shared.game.data.dto.GameStandingDto
import com.quizzgame.shared.game.data.dto.GameVoterDto
import com.quizzgame.shared.game.data.mapper.toDomain
import com.quizzgame.shared.game.data.mapper.toStandings
import com.quizzgame.shared.game.domain.entity.AnswerInteraction
import com.quizzgame.shared.game.domain.entity.GameState
import com.quizzgame.shared.game.presentation.GameUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GameRevealTest {
    private val fixture = GameFixture()
    private val question = checkNotNull(fixture.projection.snapshot.question)
    private val voter = GameVoterDto(checkNotNull(fixture.dto.self).playerId, "Ира")
    private val option = DistributionDto("c", 1, listOf(voter))
    private val reveal = GameRevealDto(listOf("c"), null, listOf(option), 0)

    @Test
    fun acceptsLegacyCountsAndOnlyShowsPublishedVotes() {
        val legacy = reveal.copy(distribution = listOf(DistributionDto("c", 1))).toDomain(question)
        assertTrue(legacy.voters.isEmpty())
        assertEquals(1, legacy.distribution["c"])
        val dto = fixture.dto
        val snapshot = dto.copy(
            phase = "reveal",
            permissions = dto.permissions.copy(canAnswer = false),
            answerProgress = null,
            reveal = reveal.copy(
                distribution = listOf(option.copy(voters = listOf(voter.copy(playerId = dto.phaseId)))),
                unansweredCount = 1,
            ),
        ).toDomain(fixture.id, fixture.member, null).snapshot
        val published = checkNotNull(snapshot.reveal)
        assertEquals("Ира", published.voters.getValue("c").single().name)
        assertFalse(published.toString().contains("Ира"))
        val state = GameUiState(GameState(snapshot = snapshot), draft = listOf("b"))
        assertTrue(state.selected.isEmpty())
        assertThrows(IllegalArgumentException::class.java) {
            dto.copy(reveal = reveal).toDomain(fixture.id, fixture.member, null)
        }
    }

    @Test
    fun validatesNamesCountsAndSingleVersusMultipleChoice() {
        val two = listOf(option, option.copy(optionId = "b"))
        listOf(
            two,
            listOf(option.copy(count = 0)),
            listOf(option.copy(count = 2, voters = listOf(voter, voter))),
            listOf(option.copy(voters = listOf(voter.copy(displayName = " ")))),
            listOf(option.copy(optionId = "unknown")),
        ).forEach { invalid ->
            assertThrows(IllegalArgumentException::class.java) {
                reveal.copy(distribution = invalid).toDomain(question)
            }
        }
        val multi = question.copy(interaction = AnswerInteraction.MultiChoice(1, 2))
        assertEquals(2, reveal.copy(distribution = two).toDomain(multi).voters.size)
    }

    @Test
    fun publishedSelectionAndOutcomeMustMatchTheAcceptedAnswer() {
        val dto = fixture.dto
        val accepted = GameAnswerDto("accepted", dto.phaseId, listOf("c"), dto.serverTime)
        val outcome = AnswerOutcomeDto(true, 1000, 2000, 1)
        val self = checkNotNull(dto.self).copy(answer = accepted, answerResult = outcome)
        val valid = dto.copy(
            phase = "reveal",
            self = self,
            reveal = reveal,
            answerProgress = null,
            permissions = dto.permissions.copy(canAnswer = false),
        )
        val snapshot = valid.toDomain(fixture.id, fixture.member, null).snapshot
        assertEquals(listOf("c"), GameUiState(GameState(snapshot)).selected)
        listOf(
            valid.copy(self = self.copy(answerResult = outcome.copy(correct = false))),
            valid.copy(self = self.copy(answer = accepted.copy(acceptedAt = dto.deadlineAt))),
            valid.copy(self = self.copy(answer = accepted.copy(acceptedAt = "2026-12-10T08:36:59Z"))),
            valid.copy(self = self.copy(answer = GameAnswerDto("missed"), answerResult = null)),
            valid.copy(reveal = reveal.copy(distribution = listOf(option.copy(optionId = "b")))),
        ).forEach { invalid ->
            assertThrows(IllegalArgumentException::class.java) { invalid.toDomain(fixture.id, fixture.member, null) }
        }
    }

    @Test
    fun publicAndPrivateScoresMustAgreeForTheSamePlayerId() {
        val dto = fixture.dto
        val self = checkNotNull(dto.self).copy(answer = null)
        val standing = GameStandingDto(self.playerId, voter.displayName, 1, self.score, 250)
        val board = dto.copy(
            phase = "leaderboard",
            question = null,
            answerProgress = null,
            permissions = dto.permissions.copy(canAnswer = false),
            self = self,
            leaderboard = listOf(standing),
        )
        assertEquals(self.score, board.toDomain(fixture.id, fixture.member, null).snapshot.self?.score)
        assertThrows(IllegalArgumentException::class.java) {
            board.copy(leaderboard = listOf(standing.copy(score = 250))).toDomain(fixture.id, fixture.member, null)
        }
    }

    @Test
    fun awardsAreOptionalAndCannotExceedTheTotal() {
        val standing = GameStandingDto(voter.playerId, voter.displayName, 1, 250)
        assertEquals(null, listOf(standing).toStandings().single().pointsAwarded)
        assertEquals(250L, listOf(standing.copy(pointsAwarded = 250)).toStandings().single().pointsAwarded)
        listOf(-1L, 251L).forEach {
            assertThrows(IllegalArgumentException::class.java) {
                listOf(standing.copy(pointsAwarded = it)).toStandings()
            }
        }
    }
}
