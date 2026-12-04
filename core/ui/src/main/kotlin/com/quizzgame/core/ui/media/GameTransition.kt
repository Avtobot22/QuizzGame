package com.quizzgame.core.ui.media

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.core.media.android.CatalogMediaLoader
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.status.quizzMotionEnabled
import com.quizzgame.core.ui.status.quizzStatusIconMotion
import com.quizzgame.core.ui.tokens.QuizzPalette
import com.quizzgame.core.ui.tokens.QuizzTypography

/** Общая композиция перехода. Экран задаёт текст, обложку, действия и навигацию. */
@Composable
fun GameTransition(
    title: String?,
    artwork: MediaSpec?,
    mediaLoader: CatalogMediaLoader?,
    tint: Color,
    status: GameTransitionStatus?,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    wide: Boolean = false,
    actions: @Composable () -> Unit = {},
    notice: @Composable () -> Unit = {},
) {
    Box(modifier.fillMaxSize()) {
        GameTransitionBackdrop(artwork, mediaLoader, tint, Modifier.matchParentSize(), wide)
        Column(
            Modifier.align(Alignment.BottomStart).windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(contentPadding).widthIn(max = if (wide) 432.dp else 520.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (title != null) {
                BasicText(
                    title,
                    Modifier.semantics { heading() },
                    style = (if (wide) QuizzTypography.displayMedium else QuizzTypography.displaySmall)
                        .copy(color = QuizzPalette.neutral100),
                )
            }
            status?.let { TransitionStatus(it, if (wide) 20.dp else 16.dp) }
            notice()
            actions()
        }
    }
}

@Composable
private fun TransitionStatus(status: GameTransitionStatus, indicatorSize: Dp) {
    val motion = quizzMotionEnabled()
    val reveal = remember(status, motion) { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(reveal) {
        if (motion) reveal.animateTo(1f, tween(GAME_TRANSITION_DURATION_MS))
    }
    Column(
        Modifier.graphicsLayer { alpha = reveal.value }.semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
        },
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (status.inProgress) {
                val icon = QuizzStatusIcon.SYNC
                Image(
                    painterResource(icon.resource),
                    contentDescription = null,
                    modifier = Modifier.size(indicatorSize).quizzStatusIconMotion(icon),
                    colorFilter = ColorFilter.tint(QuizzPalette.primary80),
                )
            }
            BasicText(status.title, style = QuizzTypography.titleLarge.copy(color = QuizzPalette.neutral100))
        }
        status.detail?.let {
            BasicText(it, style = QuizzTypography.bodyLarge.copy(color = QuizzPalette.neutral90))
        }
    }
}

internal const val GAME_TRANSITION_DURATION_MS = 240
