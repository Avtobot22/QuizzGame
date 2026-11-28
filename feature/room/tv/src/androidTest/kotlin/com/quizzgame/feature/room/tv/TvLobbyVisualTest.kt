package com.quizzgame.feature.room.tv

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.quizzgame.core.designsystem.tv.preview.QuizzTvPreviewScreen
import com.quizzgame.feature.room.tv.ui.TvLobbyContent
import com.quizzgame.feature.room.tv.ui.preview.TvLobbyPreviewProvider
import com.quizzgame.feature.room.tv.ui.tags.TvLobbyTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import java.io.File

@RunWith(Parameterized::class)
class TvLobbyVisualTest(private val index: Int, private val compact: Boolean) {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun capturesLobbyState() {
        val state = TvLobbyPreviewProvider().values.elementAt(index)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                val viewport = if (compact) Modifier.size(820.dp, 360.dp) else Modifier.size(960.dp, 540.dp)
                QuizzTvPreviewScreen(viewport) {
                    TvLobbyContent(state, {}, {})
                }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = checkNotNull(context.getExternalFilesDir("visual-previews"))
        val name = when {
            !compact -> "tv-lobby-$index.png"
            index == 2 -> "tv-lobby-compact-empty.png"
            else -> "tv-lobby-compact.png"
        }
        File(directory, name).outputStream().use { output ->
            val bitmap = compose.onNodeWithTag(TvLobbyTags.ROOT).captureToImage().asAndroidBitmap()
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
        }
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "state {0}, compact {1}")
        fun states(): List<Array<Any>> = TvLobbyPreviewProvider().values.mapIndexed { index, _ ->
            arrayOf<Any>(index, false)
        }.toList() + listOf(arrayOf<Any>(1, true), arrayOf<Any>(2, true))
    }
}
