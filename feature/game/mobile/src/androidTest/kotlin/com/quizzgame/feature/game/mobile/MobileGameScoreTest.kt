package com.quizzgame.feature.game.mobile

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.quizzgame.core.designsystem.mobile.preview.QuizzMobilePreviewScreen
import com.quizzgame.feature.game.mobile.ui.MobileGameContent
import com.quizzgame.feature.game.mobile.ui.preview.MobileGamePreviewProvider
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.domain.entity.GameStatistics
import com.quizzgame.shared.game.domain.entity.QuestionLayout
import com.quizzgame.shared.game.presentation.GameIntent
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.util.UUID

class MobileGameScoreTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun tappingAnAnswerInEitherLayoutSendsItsOriginalId() {
        val previews = MobileGamePreviewProvider().values
        val grid = previews.first { it.question?.layout == QuestionLayout.TEXT_GRID }
        val pair = previews.first { it.question?.layout == QuestionLayout.STATEMENT }
        val state = mutableStateOf(grid)
        val intents = mutableListOf<GameIntent>()
        compose.setContent {
            QuizzMobilePreviewScreen { MobileGameContent(state.value, {}) { intents.add(it) } }
        }
        val screen = MobileGameTestScreen(compose)
        screen.answer("гималаи").performScrollTo()
        screen.answer("гималаи").performClick()
        compose.runOnIdle { state.value = pair }
        screen.answer("нет").performClick()
        compose.runOnIdle {
            assertEquals(
                listOf(
                    GameIntent.Select(checkNotNull(grid.snapshot).key, "гималаи"),
                    GameIntent.Select(checkNotNull(pair.snapshot).key, "нет"),
                ),
                intents,
            )
        }
    }

    @Test
    fun publishesVotesOnlyAtRevealAndShowsTheUpdatedStandings() {
        val previews = MobileGamePreviewProvider().values
        val question = previews.first { it.snapshot?.phase == GamePhase.QUESTION_OPEN }
        val reveal = previews.first { it.snapshot?.phase == GamePhase.REVEAL }
        val board = previews.first { it.snapshot?.phase == GamePhase.LEADERBOARD }
        val leader = checkNotNull(board.snapshot?.leaderboard).first()
        val state = mutableStateOf(question)
        compose.setContent {
            QuizzMobilePreviewScreen { MobileGameContent(state.value, {}, {}) }
        }
        val screen = MobileGameTestScreen(compose)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        screen.votes("гималаи").assertDoesNotExist()
        compose.runOnIdle { state.value = reveal }
        screen.votes("гималаи").assertExists()
        val name = context.getString(R.string.game_own_name, leader.name)
        screen.text("$name, Миша").assertExists()
        compose.runOnIdle { state.value = board }
        screen.votes("гималаи").assertDoesNotExist()
        screen.standing(leader.playerId.toString()).assertTextEquals(
            context.getString(R.string.game_points_value, leader.score),
        )
        screen.rank.assertTextEquals(context.getString(R.string.game_your_rank, leader.rank))
    }

    @Test
    fun nextQuestionStartsAtTheTopAfterScrollingToTheLastAnswer() {
        val initial = MobileGamePreviewProvider().values.first { it.snapshot?.phase == GamePhase.QUESTION_OPEN }
        val snapshot = checkNotNull(initial.snapshot)
        val question = checkNotNull(snapshot.question)
        val longQuestion = question.copy(prompt = "Длинный вопрос ".repeat(120))
        val firstGame = initial.game.copy(snapshot = snapshot.copy(question = longQuestion))
        val state = mutableStateOf(initial.copy(game = firstGame))
        compose.setContent {
            QuizzMobilePreviewScreen { MobileGameContent(state.value, {}, {}) }
        }
        val screen = MobileGameTestScreen(compose)
        val last = checkNotNull(longQuestion.options.last().text)
        screen.text(last).performScrollTo()
        screen.text(last).assertIsDisplayed()
        val next = longQuestion.copy(instanceId = UUID(1, 2), index = question.index + 1)
        compose.runOnIdle {
            state.value = initial.copy(game = initial.game.copy(snapshot = snapshot.copy(question = next)))
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        screen.text(context.getString(R.string.game_question, next.index, next.total)).assertIsDisplayed()
    }

    @Test
    fun showsTotalScoreDuringPlayAndCorrectAnswersInFinalResults() {
        val previews = MobileGamePreviewProvider().values
        val question = previews.first { it.snapshot?.phase == GamePhase.QUESTION_OPEN }
        val reveal = previews.first { it.snapshot?.phase == GamePhase.REVEAL }
        val finished = previews.first { it.snapshot?.result?.self != null }
        val snapshot = checkNotNull(question.snapshot)
        val initial = snapshot.copy(self = checkNotNull(snapshot.self).copy(score = 0))
        val state = mutableStateOf(question.copy(game = question.game.copy(snapshot = initial)))
        compose.setContent {
            QuizzMobilePreviewScreen { MobileGameContent(state.value, {}, {}) }
        }

        val screen = MobileGameTestScreen(compose)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        screen.currentScore.assertTextEquals(context.getString(R.string.game_score, 0))
        compose.runOnIdle { state.value = reveal }
        screen.currentScore.assertTextEquals(context.getString(R.string.game_score, 2_250))
        compose.runOnIdle { state.value = finished }
        screen.currentScore.assertDoesNotExist()
        screen.correctAnswers.assertTextEquals(
            context.resources.getQuantityString(R.plurals.game_correct_count, 10, 8, 10),
        )
        val result = checkNotNull(finished.snapshot)
        val empty = checkNotNull(result.result).copy(self = GameStatistics(0, 0, null))
        compose.runOnIdle {
            state.value = finished.copy(game = finished.game.copy(snapshot = result.copy(result = empty)))
        }
        screen.correctAnswers.assertTextEquals(
            context.resources.getQuantityString(R.plurals.game_correct_count, 0, 0, 0),
        )
    }
}
