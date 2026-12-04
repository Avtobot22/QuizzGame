package com.quizzgame.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

/** Ячейки ряда занимают высоту самой высокой карточки с учётом реального переноса текста. */
@Composable
fun QuizzCollectionRow(columns: Int, gap: Dp, content: @Composable (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(gap),
    ) {
        repeat(columns) { index ->
            Box(Modifier.weight(1f).fillMaxHeight(), propagateMinConstraints = true) { content(index) }
        }
    }
}

/** Число ячеек, помещающихся между заданными краями с учётом зазоров. */
fun quizzCollectionColumns(width: Dp, minCell: Dp, gap: Dp): Int =
    ((width + gap) / (minCell + gap)).toInt().coerceAtLeast(1)
