package com.quizzgame.feature.gamemode.tv

import android.view.KeyEvent
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.pressKey
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import com.quizzgame.core.designsystem.tv.preview.QuizzTvPreviewScreen
import com.quizzgame.feature.gamemode.tv.presentation.TvModeHostState
import com.quizzgame.feature.gamemode.tv.ui.GameModeSelectionContent
import com.quizzgame.feature.gamemode.tv.ui.preview.BackendMode
import com.quizzgame.feature.gamemode.tv.ui.preview.GameModeSelectionPreviewProvider
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class GameModeSelectionUiTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun selectedBackendModeReceivesFocusAndRespondsToDpad() {
        var selected: GameModeId? = null
        val restored = GameModeSelectionPreviewProvider().values.last()
        compose.setContent {
            QuizzTvPreviewScreen {
                GameModeSelectionContent(restored, TvModeHostState(), {}, {}, {}, { selected = it.id })
            }
        }
        val screen = GameModeSelectionScreen(compose)
        screen.action(BackendMode).assertIsFocused()
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_CENTER))
        compose.runOnIdle { assertEquals(BackendMode, selected) }
    }
}
