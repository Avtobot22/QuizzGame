package com.quizzgame.core.designsystem.tv

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.tv.material3.LocalContentColor
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.status.QuizzStatusIcon

/** Действие уведомления с фокусом для управления с пульта. */
@Composable
fun QuizzTvNoticeAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: QuizzStatusIcon? = null,
    enabled: Boolean = true,
) {
    QuizzTvButton(onClick, modifier, enabled, style = QuizzTvButtonStyle.QUIET) {
        if (icon == null) {
            QuizzTvActionLabel(label)
        } else {
            QuizzIconLabel(icon.resource, iconSize = 18.dp, tint = LocalContentColor.current) {
                QuizzTvActionLabel(label)
            }
        }
    }
}
