package com.quizzgame.feature.library.tv

import android.graphics.Bitmap
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.pressKey
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import com.quizzgame.core.designsystem.tv.QuizzTvTheme
import com.quizzgame.feature.library.tv.presentation.TvLibraryState
import com.quizzgame.feature.library.tv.ui.TvLibraryContent
import com.quizzgame.feature.library.tv.ui.preview.TvLibraryPreviewProvider
import com.quizzgame.feature.library.tv.ui.tags.TvLibraryTags
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File

class TvLibraryVisualTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun purchaseAndRentalShareTheRowHeightAndOneActionEach() {
        showLibrary()
        val screen = LibraryVisualScreen(compose)
        screen.entry("quiz").assertIsDisplayed()
        screen.entry("cinema").assertIsDisplayed()
        assertEquals(screen.height("quiz"), screen.height("cinema"), 1f)
        assertEquals(screen.height("quiz"), screen.catalogTileHeight(), 1f)
        compose.onNodeWithTag(TvLibraryTags.entry("cinema")).performSemanticsAction(SemanticsActions.RequestFocus)
        screen.entry("cinema").assertIsFocused()
        onView(isRoot()).perform(pressKey(KeyEvent.KEYCODE_DPAD_CENTER))
        compose.waitForIdle()
        assertEquals("cinema", opened)
        capture("library.png")
    }

    @Test
    fun restoreErrorKeepsTheCollectionVisible() {
        showLibrary(restoreError = true)
        val screen = LibraryVisualScreen(compose)
        screen.entry("quiz").assertIsDisplayed()
        screen.entry("cinema").assertIsDisplayed()
        capture("library-restore-error.png")
    }

    private var opened: String? = null

    private fun showLibrary(restoreError: Boolean = false) {
        val state = TvLibraryPreviewProvider().values.filterIsInstance<TvLibraryState.Content>()
            .first { it.items.isNotEmpty() && (it.problem != null) == restoreError }
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                QuizzTvTheme {
                    Box(Modifier.size(960.dp, 540.dp)) {
                        TvLibraryContent(state, {}, {}, { opened = it })
                    }
                }
            }
        }
    }

    private fun capture(name: String) {
        val directory = checkNotNull(compose.activity.getExternalFilesDir("visual-previews"))
        File(directory, name).outputStream().use { output ->
            val bitmap = compose.onNodeWithTag(TvLibraryTags.ROOT).captureToImage().asAndroidBitmap()
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
        }
    }
}
