package com.quizzgame.feature.gamemode.mobile

import androidx.compose.ui.test.junit4.createComposeRule
import com.quizzgame.core.designsystem.mobile.preview.QuizzMobilePreviewScreen
import com.quizzgame.feature.gamemode.mobile.ui.GameModeSelectionContent
import com.quizzgame.feature.gamemode.mobile.ui.preview.BackendMode
import com.quizzgame.feature.gamemode.mobile.ui.preview.GameModeSelectionPreviewProvider
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class GameModeSelectionUiTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun onlyPaidModeOffersAnActionWhenBrowsingOnMobile() {
        var selected: GameModeId? = null
        val restored = GameModeSelectionPreviewProvider().values.last()
        compose.setContent {
            QuizzMobilePreviewScreen {
                GameModeSelectionContent(restored, {}, {}, { selected = it.id })
            }
        }
        val screen = GameModeSelectionScreen(compose)
        screen.action(GameModeId("classic")).assertDoesNotExist()
        screen.action(GameModeId("season")).assertDoesNotExist()
        screen.action(BackendMode).performClick()
        compose.runOnIdle { assertEquals(BackendMode, selected) }
    }
}
