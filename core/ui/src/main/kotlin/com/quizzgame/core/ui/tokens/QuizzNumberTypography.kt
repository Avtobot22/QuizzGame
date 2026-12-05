package com.quizzgame.core.ui.tokens

import androidx.compose.ui.text.TextStyle

/** Включает цифры равной ширины для кодов и цен. */
fun TextStyle.withTabularNumbers(): TextStyle = copy(fontFeatureSettings = "tnum")
