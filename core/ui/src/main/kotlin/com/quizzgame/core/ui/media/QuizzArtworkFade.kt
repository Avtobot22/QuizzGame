package com.quizzgame.core.ui.media

/** Доля изображения, которая растворяется в принимающую поверхность. */
enum class QuizzArtworkFade(internal val start: Float) {
    SOFT(SoftStart),
    MEDIUM(MediumStart),
    STRONG(StrongStart),
    EXTRA_STRONG(ExtraStrongStart),
}

private const val SoftStart = 0.8f
private const val MediumStart = 0.68f
private const val StrongStart = 0.54f
private const val ExtraStrongStart = 0.39f
