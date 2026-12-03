package com.quizzgame.core.designsystem.tv.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.tv.material3.Icon
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.core.media.android.CatalogMediaLoader
import com.quizzgame.core.ui.media.QuizzCatalogArtwork

val LocalTvMediaLoader = staticCompositionLocalOf<CatalogMediaLoader?> { null }

/** Изображение декоративное, его доступное имя предоставляет карточка или вкладка. */
@Composable
fun QuizzTvMedia(
    media: MediaSpec,
    modifier: Modifier = Modifier,
    localResource: Int? = null,
    placeholderBrush: Brush? = null,
    cropToFill: Boolean = false,
) {
    if (media is MediaSpec.Icon && localResource != null) {
        Icon(
            painterResource(localResource),
            contentDescription = null,
            modifier = modifier,
            tint = media.presentation.tint.themeColor(LocalContentColor.current),
        )
        return
    }
    val colors = MaterialTheme.colorScheme
    QuizzCatalogArtwork(
        media,
        LocalTvMediaLoader.current,
        colors.primary,
        colors.tertiary,
        modifier,
        placeholderBrush,
        cropToFill,
    )
}
