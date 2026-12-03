package com.quizzgame.core.ui.media

import android.animation.ValueAnimator
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.core.media.android.CatalogMediaLoader
import com.quizzgame.core.ui.LocalQuizzCatalogColors
import com.quizzgame.core.ui.QuizzSceneIllustration
import com.quizzgame.core.ui.R
import com.quizzgame.core.ui.tokens.QuizzCatalogDimensions

/** Декоративная обложка каталога с общей заглушкой и параметрами изображения из MediaSpec. */
@Composable
fun QuizzCatalogArtwork(
    media: MediaSpec,
    mediaLoader: CatalogMediaLoader?,
    primary: Color,
    accent: Color,
    modifier: Modifier = Modifier,
    placeholderBrush: Brush? = null,
    cropToFill: Boolean = false,
    fadeTo: Color? = null,
) {
    val catalogColors = LocalQuizzCatalogColors.current
    val brush = placeholderBrush
        ?: Brush.linearGradient(listOf(catalogColors.artworkStart, fadeTo ?: catalogColors.artworkEnd))
    Box(modifier.background(brush), contentAlignment = Alignment.Center) {
        val bundledCover = media.bundledCover()
        if (bundledCover != null && mediaLoader == null) {
            Image(
                painterResource(bundledCover),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            CatalogPlaceholder(primary, accent)
            if (mediaLoader != null && media.hasCatalogArtwork()) {
                key(media, mediaLoader) { CatalogImage(media, mediaLoader, cropToFill, bundledCover) }
            }
        }
        if (fadeTo != null) {
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .height(QuizzCatalogDimensions.artworkFadeHeight.dp)
                    .background(Brush.verticalGradient(listOf(fadeTo.copy(alpha = 0f), fadeTo))),
            )
        }
    }
}

private fun MediaSpec.bundledCover(): Int? = when ((this as? MediaSpec.Asset)?.name) {
    "quiz.cover.space" -> R.drawable.quizz_cover_space
    "quiz.cover.cinema" -> R.drawable.quizz_cover_cinema
    else -> null
}

/** Известный источник обложки. Загрузка удалённого изображения по-прежнему может завершиться ошибкой. */
fun MediaSpec.hasCatalogArtwork(): Boolean =
    this is MediaSpec.Remote || this is MediaSpec.Embedded || bundledCover() != null

@Composable
private fun CatalogPlaceholder(primary: Color, accent: Color) {
    val illustration = Modifier.layout { measurable, constraints ->
        val available = minOf(constraints.maxWidth, constraints.maxHeight)
        val size = if (available == Constraints.Infinity) 128.dp.roundToPx() else (available * 0.8f).toInt()
        val placeable = measurable.measure(Constraints.fixed(size, size))
        layout(size, size) { placeable.placeRelative(0, 0) }
    }
    QuizzSceneIllustration(primary, accent, illustration) {
        Image(
            painterResource(R.drawable.ic_quizz_quiz),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(0.28f),
            colorFilter = ColorFilter.tint(primary),
        )
    }
}

@Composable
private fun CatalogImage(media: MediaSpec, mediaLoader: CatalogMediaLoader, cropToFill: Boolean, bundledCover: Int?) {
    val context = LocalContext.current
    val source = when (media) {
        is MediaSpec.Remote -> remember(media.url, mediaLoader) { mediaLoader.remoteSource(media.url) }
        is MediaSpec.Embedded -> {
            val bytes by produceState<ByteArray?>(null, media, mediaLoader) {
                value = mediaLoader.embeddedSource(media)
            }
            bytes
        }
        else -> bundledCover
    } ?: return
    val presentation = media.presentation
    val duration = if (presentation.transition != "none" && ValueAnimator.areAnimatorsEnabled()) {
        presentation.durationMs
    } else {
        0
    }
    val request = remember(context, source, duration) {
        ImageRequest.Builder(context).data(source).crossfade(duration).build()
    }
    AsyncImage(
        model = request,
        imageLoader = mediaLoader.loader,
        contentDescription = null,
        modifier = if (cropToFill) Modifier.fillMaxSize() else Modifier.fillMaxSize().blur(presentation.blurRadius.dp),
        contentScale = if (presentation.contain && !cropToFill) ContentScale.Fit else ContentScale.Crop,
    )
}
