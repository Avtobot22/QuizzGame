package com.quizzgame.feature.room.mobile

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.espresso.Espresso.pressBack
import com.quizzgame.core.designsystem.mobile.preview.QuizzMobilePreviewScreen
import com.quizzgame.feature.room.mobile.presentation.MobileLobbyIntent
import com.quizzgame.feature.room.mobile.presentation.MobileLobbyState
import com.quizzgame.feature.room.mobile.ui.MobileLobbyContent
import com.quizzgame.feature.room.mobile.ui.preview.MobileLobbyPreviewProvider
import com.quizzgame.feature.room.mobile.ui.tags.MobileLobbyTags
import com.quizzgame.shared.room.domain.entity.session.RoomStreamState
import com.quizzgame.shared.room.domain.entity.snapshot.RoomPhase
import io.github.kakaocup.compose.node.builder.NodeMatcher
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import com.quizzgame.shared.room.R as RoomR

class MobileLobbyUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun readyUsesTheCurrentPlayerAndBackRequiresConfirmation() {
        val state = MobileLobbyPreviewProvider().values.first { it.stream is RoomStreamState.Active }
        val sent = mutableListOf<MobileLobbyIntent>()
        val feedback = mutableListOf<HapticFeedbackType>()
        val haptic = object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                feedback.add(hapticFeedbackType)
            }
        }
        val screen = MobileLobbyScreenObject(compose)
        val label = InstrumentationStrings(compose.activity).leave
        compose.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                QuizzMobilePreviewScreen { MobileLobbyContent(state, {}, sent::add) }
            }
        }
        screen.ready.performClick()
        pressBack()
        screen.confirmation(label).assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(listOf(MobileLobbyIntent.SetReady(false)), sent)
            assertEquals(listOf(HapticFeedbackType.ToggleOff), feedback)
        }
    }

    @Test
    fun startedScreenShowsTheGameTitleAndSystemBackCanLeave() {
        val state = MobileLobbyPreviewProvider().values.first { it.snapshot?.phase == RoomPhase.IN_GAME }
        val screen = MobileLobbyScreenObject(compose)
        compose.setContent { QuizzMobilePreviewScreen { MobileLobbyContent(state, {}, {}) } }

        screen.exit.assertIsDisplayed()
        screen.text(requireNotNull(state.entry).title).assertIsDisplayed()
        pressBack()
        screen.confirmation(InstrumentationStrings(compose.activity).leave).assertIsDisplayed()
    }

    @Test
    fun startingTellsThePlayerToWatchTheTvAndKeepsLeaveAvailable() {
        val state = MobileLobbyPreviewProvider().values.first { it.snapshot?.phase == RoomPhase.STARTING }
        val screen = MobileLobbyScreenObject(compose)
        compose.setContent { QuizzMobilePreviewScreen { MobileLobbyContent(state, {}, {}) } }

        screen.text(compose.activity.getString(RoomR.string.room_starting)).assertIsDisplayed()
        screen.text(compose.activity.getString(R.string.room_starting_description)).assertIsDisplayed()
        screen.ready.assertDoesNotExist()
        screen.exit.assertIsDisplayed()
    }

    @Test
    fun unavailableRoomHasAReturnToPlayAction() {
        val state = MobileLobbyPreviewProvider().values.first { it.stream is RoomStreamState.Failed }
        val screen = MobileLobbyScreenObject(compose)
        var returned = false
        compose.setContent { QuizzMobilePreviewScreen { MobileLobbyContent(state, { returned = true }, {}) } }

        screen.exit.performClick()
        compose.runOnIdle { assertEquals(true, returned) }
    }

    @Test
    fun showsTheGameDetailsFromTheCatalog() {
        val state = MobileLobbyPreviewProvider().values.first { it.stream is RoomStreamState.Active }
        val screen = MobileLobbyScreenObject(compose)
        val description = requireNotNull(state.gameInfo?.description)
        val questions = compose.activity.resources.getQuantityString(R.plurals.room_game_questions, 12, 12)
        compose.setContent { QuizzMobilePreviewScreen { MobileLobbyContent(state, {}, {}) } }

        screen.text(description).assertIsDisplayed()
        screen.text(questions).assertIsDisplayed()
    }

    @Test
    fun exitRetryKeepsTheSameAccessibleActionInLobbyAndAfterStart() {
        val failures = MobileLobbyPreviewProvider().values
            .filter { it.commandError?.command == MobileLobbyIntent.Leave }.toList()
        val state = mutableStateOf(failures.first())
        val screen = MobileLobbyScreenObject(compose)
        val retry = compose.activity.getString(RoomR.string.room_retry)
        var retried = 0
        compose.setContent {
            QuizzMobilePreviewScreen {
                MobileLobbyContent(state.value, {}) { if (it == MobileLobbyIntent.RetryCommand) retried++ }
            }
        }

        screen.retry(retry).performClick()
        compose.runOnIdle { state.value = failures.last() }
        screen.text(compose.activity.getString(RoomR.string.room_leave_unconfirmed)).assertIsDisplayed()
        screen.text(compose.activity.getString(RoomR.string.room_started)).assertDoesNotExist()
        screen.retry(retry).performClick()

        compose.runOnIdle { assertEquals(2, retried) }
    }

    @Test
    fun backCannotSendAnotherLeaveWhileTheFirstRequestIsPending() {
        val waiting = MobileLobbyPreviewProvider().values.first { it.snapshot?.phase == RoomPhase.STARTING }
        val pending = MobileLobbyPreviewProvider().values.first(MobileLobbyState::exiting)
        val state = mutableStateOf(waiting)
        val screen = MobileLobbyScreenObject(compose)
        val sent = mutableListOf<MobileLobbyIntent>()
        compose.setContent { QuizzMobilePreviewScreen { MobileLobbyContent(state.value, {}, sent::add) } }

        screen.text(compose.activity.getString(RoomR.string.room_started)).assertDoesNotExist()
        pressBack()
        screen.confirmLeave(compose.activity.getString(R.string.room_leave)).performClick()
        compose.runOnIdle { state.value = pending }
        pressBack()

        screen.text(compose.activity.getString(R.string.room_leave_pending)).assertIsDisplayed()
        screen.text(compose.activity.getString(RoomR.string.room_started)).assertDoesNotExist()
        screen.exit.assertDoesNotExist()
        compose.runOnIdle { assertEquals(listOf(MobileLobbyIntent.Leave), sent) }
    }

    private class InstrumentationStrings(activity: ComponentActivity) {
        val leave: String = activity.getString(R.string.room_leave_title)
    }
}

private class MobileLobbyScreenObject(private val provider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<MobileLobbyScreenObject>(provider) {
    val ready = KNode(provider) { hasTestTag(MobileLobbyTags.READY) }
    val exit = KNode(provider) { hasTestTag(MobileLobbyTags.EXIT) }
    fun confirmation(title: String) = text(title)
    fun confirmLeave(label: String) = KNode(provider, NodeMatcher(hasText(label) and hasAnyAncestor(isDialog())))
    fun retry(label: String) = KNode(provider) { hasContentDescription(label) }
    fun text(value: String) = KNode(provider) { hasText(value) }
}
