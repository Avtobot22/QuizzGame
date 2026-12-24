package com.quizzgame.feature.game.tv

import android.view.KeyEvent
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.pressKey
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import androidx.test.platform.app.InstrumentationRegistry
import com.quizzgame.core.designsystem.tv.preview.QuizzTvPreviewScreen
import com.quizzgame.core.ui.rememberScoreProgress
import com.quizzgame.feature.game.tv.ui.TvGameContent
import com.quizzgame.feature.game.tv.ui.preview.TvGamePreviewProvider
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.domain.entity.GameStatistics
import com.quizzgame.shared.game.presentation.GameIntent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TvGameScoreTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun pointsAnimateOncePerPhaseAndStayAtTheConfirmedTotal() {
        compose.mainClock.autoAdvance = false
        val version = mutableStateOf(1)
        lateinit var progress: State<Float>
        compose.setContent {
            val current = rememberScoreProgress(phaseId = "summary", enabled = version.value > 0)
            SideEffect { progress = current }
        }

        compose.mainClock.advanceTimeBy(400)
        compose.runOnIdle { assertTrue(progress.value > 0f && progress.value < 1f) }
        compose.mainClock.advanceTimeBy(600)
        compose.runOnIdle {
            assertEquals(1f, progress.value)
            version.value = 2
        }
        compose.mainClock.advanceTimeByFrame()
        compose.runOnIdle { assertEquals(1f, progress.value) }
    }

    @Test
    fun publishesVotesOnlyAtRevealAndShowsTheUpdatedStandings() {
        val previews = TvGamePreviewProvider().values
        val question = previews.first { it.snapshot?.phase == GamePhase.QUESTION_OPEN }
        val reveal = previews.first { it.snapshot?.phase == GamePhase.REVEAL }
        val board = previews.first { it.snapshot?.phase == GamePhase.LEADERBOARD }
        val leader = checkNotNull(board.snapshot?.leaderboard).first()
        val state = mutableStateOf(question)
        compose.setContent {
            QuizzTvPreviewScreen { TvGameContent(state.value, {}, {}) }
        }
        val screen = TvGameTestScreen(compose)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        screen.votes("гималаи").assertDoesNotExist()
        screen.details.assertDoesNotExist()
        compose.runOnIdle { state.value = reveal }
        screen.votes("гималаи").assertExists()
        screen.details.assertTextEquals(context.getString(R.string.game_votes))
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_RIGHT))
        screen.details.assertIsFocused()
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_CENTER))
        onView(isRoot()).inRoot(isDialog()).perform(pressKey(KeyEvent.KEYCODE_BACK))
        screen.details.assertIsFocused()
        compose.runOnIdle { state.value = board }
        screen.details.assertDoesNotExist()
        screen.votes("гималаи").assertDoesNotExist()
        screen.standing(leader.playerId.toString()).assertTextEquals(
            context.getString(R.string.game_points_value, leader.score),
        )
    }

    @Test
    fun advanceRequiresHostPresenceAndSendsTheDisplayedPhase() {
        val reveal = TvGamePreviewProvider().values.first { it.snapshot?.phase == GamePhase.REVEAL }
        val state = mutableStateOf(reveal.copy(game = reveal.game.copy(presenceReady = false)))
        val intents = mutableListOf<GameIntent>()
        compose.setContent {
            QuizzTvPreviewScreen { TvGameContent(state.value, {}) { intents.add(it) } }
        }
        val screen = TvGameTestScreen(compose)
        screen.advance.assertIsNotEnabled()
        compose.runOnIdle { state.value = reveal }
        screen.advance.assertIsEnabled()
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_RIGHT), pressKey(KeyEvent.KEYCODE_DPAD_DOWN))
        screen.advance.assertIsFocused()
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_CENTER))
        compose.runOnIdle {
            assertEquals(GameIntent.Command(checkNotNull(reveal.snapshot).key, GameCommand.ADVANCE), intents.single())
        }
    }

    @Test
    fun deadlineReturnsRemoteFocusToHomeUntilTheServerClosesTheQuestion() {
        val solo = TvGamePreviewProvider().values.first {
            it.snapshot?.phase == GamePhase.QUESTION_OPEN && it.currentScore != null
        }
        val state = mutableStateOf(solo)
        compose.setContent {
            QuizzTvPreviewScreen { TvGameContent(state.value, {}, {}) }
        }
        val screen = TvGameTestScreen(compose)
        screen.home.assertIsNotFocused()
        compose.runOnIdle {
            val deadline = checkNotNull(solo.snapshot?.timing?.deadlineAt)
            val expired = checkNotNull(solo.game.anchor).copy(serverUtcMillis = deadline.toEpochMilli())
            state.value = solo.copy(game = solo.game.copy(anchor = expired))
        }
        screen.home.assertIsFocused()
    }

    @Test
    fun showsPersonalScoreAndStatisticsWhenThePlayerAnswersOnTv() {
        val previews = TvGamePreviewProvider().values
        val public = previews.first { it.snapshot?.phase == GamePhase.QUESTION_OPEN && it.currentScore == null }
        val solo = previews.first { it.snapshot?.phase == GamePhase.QUESTION_OPEN && it.currentScore != null }
        val finished = previews.first { it.snapshot?.result?.self != null }
        val state = mutableStateOf(public)
        compose.setContent {
            QuizzTvPreviewScreen { TvGameContent(state.value, {}, {}) }
        }

        val screen = TvGameTestScreen(compose)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        screen.currentScore.assertDoesNotExist()
        compose.runOnIdle { state.value = solo }
        screen.currentScore.assertTextEquals(context.getString(R.string.game_score, 2_000))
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
