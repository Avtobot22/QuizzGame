package com.quizzgame.feature.library.mobile

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileTheme
import com.quizzgame.feature.library.mobile.presentation.MobileLibraryOperation
import com.quizzgame.feature.library.mobile.presentation.MobileLibraryState
import com.quizzgame.feature.library.mobile.ui.MobileLibraryContent
import com.quizzgame.feature.library.mobile.ui.preview.MobileLibraryPreviewProvider
import com.quizzgame.feature.library.mobile.ui.tags.MobileLibraryTags
import com.quizzgame.shared.library.domain.entity.LibraryFailure
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File

class MobileLibraryVisualTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun purchaseAndRentalShareTheRowHeightAndOneActionEach() {
        showLibrary()
        val screen = LibraryVisualScreen(compose)
        screen.entry("quiz").assertIsDisplayed()
        screen.entry("cinema").assertIsDisplayed()
        assertEquals(screen.height("quiz"), screen.height("cinema"), 1f)
        assertEquals(screen.height("quiz"), screen.height("waiting-cinema"), 1f)
        screen.entry("cinema").performClick()
        assertEquals("cinema", opened)
        capture("library.png")
    }

    @Test
    fun darkLibraryWithLargeTextKeepsRentalTerms() {
        showLibrary(dark = true, fontScale = 1.6f)
        val screen = LibraryVisualScreen(compose)
        screen.entry("quiz").assertIsDisplayed()
        screen.entry("cinema").assertIsDisplayed()
        capture("library-dark-large.png")
    }

    @Test
    fun initialAndAppendPlaceholdersUseTheSameGeometryAsGames() {
        showLibrary()
        val screen = LibraryVisualScreen(compose)
        val height = screen.height("quiz")
        compose.runOnIdle { current.value = MobileLibraryState.Loading }
        assertEquals(height, screen.loadingHeight(0), 1f)
        capture("library-loading.png")
        compose.runOnIdle {
            current.value = content.copy(nextCursor = "next", operation = MobileLibraryOperation.LOAD_MORE)
        }
        assertEquals(height, screen.loadingHeight(0), 1f)
        capture("library-pagination.png")
    }

    @Test
    fun emptyAndRestoreErrorKeepTheLibraryUsable() {
        current.value = MobileLibraryState.Content(emptyList())
        showLibrary()
        capture("library-empty.png")
        compose.runOnIdle { current.value = content.copy(problem = LibraryFailure.AccountConflict) }
        LibraryVisualScreen(compose).entry("quiz").assertIsDisplayed()
        capture("library-restore-error.png")
    }

    private var opened: String? = null
    private val content = MobileLibraryPreviewProvider().values.filterIsInstance<MobileLibraryState.Content>()
        .first { it.items.isNotEmpty() }
    private val current = mutableStateOf<MobileLibraryState>(content)

    private fun showLibrary(dark: Boolean = false, fontScale: Float = 1f) {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, fontScale)) {
                QuizzMobileTheme(darkTheme = dark) {
                    Box(Modifier.size(380.dp, 800.dp)) {
                        MobileLibraryContent(current.value, {}, {}, { opened = it })
                    }
                }
            }
        }
    }

    private fun capture(name: String) {
        val directory = checkNotNull(compose.activity.getExternalFilesDir("visual-previews"))
        File(directory, name).outputStream().use { output ->
            val bitmap = compose.onNodeWithTag(MobileLibraryTags.ROOT).captureToImage().asAndroidBitmap()
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
        }
    }
}
