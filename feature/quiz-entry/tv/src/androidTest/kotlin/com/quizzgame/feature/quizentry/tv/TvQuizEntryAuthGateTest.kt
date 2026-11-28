package com.quizzgame.feature.quizentry.tv

import android.graphics.Bitmap
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.pressKey
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import androidx.test.platform.app.InstrumentationRegistry
import com.quizzgame.core.designsystem.tv.preview.QuizzTvPreviewScreen
import com.quizzgame.feature.quizentry.tv.presentation.TvQuizEntryIntent
import com.quizzgame.feature.quizentry.tv.presentation.TvQuizEntryState
import com.quizzgame.feature.quizentry.tv.ui.content.TvQuizEntryStateContent
import com.quizzgame.feature.quizentry.tv.ui.preview.TvQuizEntryPreviewProvider
import com.quizzgame.feature.quizentry.tv.ui.tags.TvQuizEntryTags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File
import com.quizzgame.core.ui.R as UiR

class TvQuizEntryAuthGateTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun protectedQuizKeepsPlayLabelAndReturnsFocusAfterCancel() {
        val signIns = mutableListOf<Boolean>()
        showQuiz(protected = true, onSignIn = signIns::add)
        val screen = QuizAuthGateScreen(compose)
        screen.play.assertTextEquals(compose.activity.getString(UiR.string.quizz_action_play))
        screen.text(compose.activity.getString(R.string.quiz_entry_room_auth_required)).assertIsDisplayed()
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_DOWN))
        screen.play.assertIsFocused()
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_CENTER))
        screen.prompt.assertIsDisplayed()
        captureDialog()
        screen.text(compose.activity.getString(UiR.string.quizz_confirmation_cancel)).assertIsFocused()
        onView(isRoot()).inRoot(isDialog()).perform(pressKey(KeyEvent.KEYCODE_BACK))
        screen.prompt.assertDoesNotExist()
        screen.play.assertIsFocused()
        compose.runOnIdle { assertEquals(emptyList<Boolean>(), signIns) }

        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_CENTER))
        onView(isRoot()).inRoot(isDialog()).perform(pressKey(KeyEvent.KEYCODE_DPAD_RIGHT))
        onView(isRoot()).inRoot(isDialog()).perform(pressKey(KeyEvent.KEYCODE_DPAD_CENTER))
        compose.runOnIdle { assertEquals(listOf(true), signIns) }
    }

    @Test
    fun guestQuizStartsFromPlayWithoutASignInPrompt() {
        val intents = mutableListOf<TvQuizEntryIntent>()
        showQuiz(protected = false, onIntent = intents::add)
        val screen = QuizAuthGateScreen(compose)
        screen.play.assertTextEquals(compose.activity.getString(UiR.string.quizz_action_play))
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_DOWN))
        screen.play.assertIsFocused()
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_CENTER))
        screen.prompt.assertDoesNotExist()
        compose.runOnIdle { assertEquals(listOf(TvQuizEntryIntent.CreateRoom), intents) }
    }

    private fun showQuiz(
        protected: Boolean,
        onIntent: (TvQuizEntryIntent) -> Unit = {},
        onSignIn: (Boolean) -> Unit = {},
    ) {
        val state = TvQuizEntryPreviewProvider().values.filterIsInstance<TvQuizEntryState.Content>()
            .first { it.value.available && it.value.requiresAuthentication == protected }
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                QuizzTvPreviewScreen(Modifier.size(960.dp, 540.dp)) {
                    TvQuizEntryStateContent(state, onIntent, {}, Modifier, onSignIn)
                }
            }
        }
    }

    private fun captureDialog() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = checkNotNull(context.getExternalFilesDir("visual-previews"))
        val image = compose.onNodeWithTag(TvQuizEntryTags.SIGN_IN_PROMPT).captureToImage().asAndroidBitmap()
        File(directory, "quiz-entry-sign-in.png").outputStream().use { output ->
            check(image.compress(Bitmap.CompressFormat.PNG, 100, output))
        }
    }
}

private class QuizAuthGateScreen(private val provider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<QuizAuthGateScreen>(provider) {
    val play = KNode(provider) { hasTestTag(TvQuizEntryTags.CREATE_ROOM) }
    val prompt = KNode(provider) { hasTestTag(TvQuizEntryTags.SIGN_IN_PROMPT) }

    fun text(value: String) = KNode(provider) { hasText(value) }
}
