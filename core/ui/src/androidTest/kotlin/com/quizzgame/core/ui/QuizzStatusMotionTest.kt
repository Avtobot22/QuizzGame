package com.quizzgame.core.ui

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.quizzgame.core.ui.media.GameTransition
import com.quizzgame.core.ui.media.GameTransitionStatus
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.status.quizzStatusIconMotion
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

@RunWith(Parameterized::class)
class QuizzStatusMotionTest(private val motionScale: Float) {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>(effectContext = TestMotionDurationScale(motionScale))

    @Test
    fun reconnectIconOnlyMovesWhenMotionIsEnabled() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Box(Modifier.size(80.dp).testTag(FRAME), contentAlignment = Alignment.Center) {
                val icon = QuizzStatusIcon.SYNC
                Image(painterResource(icon.resource), null, Modifier.size(36.dp).quizzStatusIconMotion(icon))
            }
        }
        compose.mainClock.advanceTimeByFrame()
        val before = frame()
        compose.mainClock.advanceTimeBy(400)
        assertEquals(motionScale == 0f, before.sameAs(frame()))
    }

    @Test
    fun transitionIndicatorRespectsMotionScaleAndStopsAfterConfirmation() {
        val started = mutableStateOf(false)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalQuizzCatalogColors provides QuizzCatalogPalettes.Dark) {
                val status = if (started.value) {
                    GameTransitionStatus("Game started")
                } else {
                    GameTransitionStatus("Preparing the game", inProgress = true)
                }
                GameTransition(
                    title = "Cinema",
                    artwork = null,
                    mediaLoader = null,
                    tint = Color(0xFF006A64),
                    status = status,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.size(280.dp).testTag(FRAME),
                )
            }
        }
        compose.mainClock.advanceTimeByFrame()
        val waiting = frame()
        compose.mainClock.advanceTimeBy(480)
        assertEquals(motionScale == 0f, waiting.sameAs(frame()))

        compose.runOnIdle { started.value = true }
        compose.mainClock.advanceTimeBy(600)
        val confirmed = frame()
        assertEquals(false, waiting.sameAs(confirmed))
        compose.mainClock.advanceTimeBy(900)
        assertEquals(true, confirmed.sameAs(frame()))
    }

    private fun frame(): Bitmap = compose.onNodeWithTag(FRAME).captureToImage().asAndroidBitmap()

    companion object {
        private const val FRAME = "reconnecting-icon-frame"

        @JvmStatic
        @Parameterized.Parameters(name = "motion scale {0}")
        fun motionScales() = listOf(0f, 1f)
    }
}
