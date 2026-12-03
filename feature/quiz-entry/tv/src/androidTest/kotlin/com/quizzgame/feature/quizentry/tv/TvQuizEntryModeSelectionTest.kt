package com.quizzgame.feature.quizentry.tv

import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.pressKey
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import com.quizzgame.core.designsystem.tv.preview.QuizzTvPreviewScreen
import com.quizzgame.feature.quizentry.tv.presentation.TvQuizEntryState
import com.quizzgame.feature.quizentry.tv.ui.content.TvQuizEntryStateContent
import com.quizzgame.feature.quizentry.tv.ui.preview.TvQuizEntryPreviewProvider
import com.quizzgame.feature.quizentry.tv.ui.tags.TvQuizEntryTags
import com.quizzgame.shared.catalog.domain.entity.CommerceStatus
import com.quizzgame.shared.catalog.domain.entity.CommerceSummary
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TvQuizEntryModeSelectionTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun freeQuizOpensModeSelectionFromDpad() = opensModeSelection(CommerceStatus.FREE)

    @Test
    fun lockedQuizOpensModeSelectionBeforeAuthentication() = opensModeSelection(CommerceStatus.LOCKED)

    private fun opensModeSelection(status: CommerceStatus) {
        var opened = 0
        val base = TvQuizEntryPreviewProvider().values.filterIsInstance<TvQuizEntryState.Content>().first().value
        val state = TvQuizEntryState.Content(base.copy(commerce = CommerceSummary(status)))
        compose.setContent {
            QuizzTvPreviewScreen(Modifier.size(960.dp, 540.dp)) {
                TvQuizEntryStateContent(state, {}, {}, Modifier, {}, onModes = { opened += 1 })
            }
        }
        val screen = QuizEntryScreen(compose)
        screen.chooseMode.assertIsFocused()
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_CENTER))
        compose.runOnIdle { assertEquals(1, opened) }
    }
}

private class QuizEntryScreen(provider: SemanticsNodeInteractionsProvider) : ComposeScreen<QuizEntryScreen>(provider) {
    val chooseMode = KNode(provider) { hasTestTag(TvQuizEntryTags.SELECT_MODE) }
}
