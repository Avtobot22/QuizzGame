package com.quizzgame.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

/** Общая отметка избранного для карточек и деталей игры. */
@Composable
fun QuizzFavoriteMark(
    containerColor: Color,
    iconColor: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    Box(modifier.size(32.dp).background(containerColor, CircleShape), contentAlignment = Alignment.Center) {
        Image(
            painterResource(R.drawable.ic_quizz_favorite),
            contentDescription,
            Modifier.size(16.dp),
            colorFilter = ColorFilter.tint(iconColor),
        )
    }
}
