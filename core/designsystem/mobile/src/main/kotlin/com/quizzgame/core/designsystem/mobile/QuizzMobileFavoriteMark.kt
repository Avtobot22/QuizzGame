package com.quizzgame.core.designsystem.mobile

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.quizzgame.core.ui.QuizzFavoriteMark

/** Отметка сохранённого элемента. Доступное имя можно передать отдельно от видимой подписи. */
@Composable
fun QuizzMobileFavoriteMark(contentDescription: String?, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    QuizzFavoriteMark(colors.tertiaryContainer, colors.onTertiaryContainer, contentDescription, modifier)
}
