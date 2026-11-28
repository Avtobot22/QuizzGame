package com.quizzgame.core.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp

/** Пиктограмма формы в фирменной иллюстрации. Логотип провайдера сохраняет свои цвета и размер. */
@Composable
fun QuizzAuthArtwork(
    @DrawableRes icon: Int,
    primary: Color,
    accent: Color,
    size: Dp,
    iconSize: Dp,
    branded: Boolean = false,
) {
    val displaySize = if (branded) iconSize else iconSize * opticalScale(icon)
    QuizzSceneIllustration(primary, accent, Modifier.size(size)) {
        Image(
            painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(displaySize),
            colorFilter = if (branded) null else ColorFilter.tint(primary),
        )
    }
}

private fun opticalScale(@DrawableRes icon: Int): Float = when (icon) {
    R.drawable.ic_quizz_monochrome -> LOGO_OPTICAL_SCALE
    R.drawable.ic_quizz_room -> TV_OPTICAL_SCALE
    else -> 1f
}

private const val LOGO_OPTICAL_SCALE = 1.5f
private const val TV_OPTICAL_SCALE = 1.04f
