package com.quizzgame.core.designsystem.tv

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import com.quizzgame.core.ui.R
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.status.quizzStatusIconMotion

/** Кнопка обновления с тем же оформлением на всех экранах TV. */
@Composable
fun QuizzTvRefreshButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    refreshing: Boolean = false,
) {
    QuizzTvButton(
        onClick,
        modifier,
        enabled = enabled && !refreshing,
        style = QuizzTvButtonStyle.SECONDARY,
    ) {
        val motion = if (refreshing) Modifier.quizzStatusIconMotion(QuizzStatusIcon.SYNC) else Modifier
        Icon(painterResource(R.drawable.ic_quizz_refresh), null, Modifier.size(18.dp).then(motion))
        QuizzTvActionLabel(label, Modifier.padding(start = 8.dp))
    }
}
