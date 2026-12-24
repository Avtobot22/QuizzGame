package com.quizzgame.feature.quizentry.mobile.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.quizzgame.core.designsystem.mobile.QuizzButton
import com.quizzgame.core.designsystem.mobile.QuizzButtonStyle
import com.quizzgame.feature.quizentry.mobile.R
import com.quizzgame.shared.catalog.domain.entity.QuizEntry
import com.quizzgame.shared.commerce.R as CommerceR

@Composable
internal fun MobileEntryModeAction(entry: QuizEntry, onModes: () -> Unit) {
    if (!entry.available) return
    val res = if (entry.modes.isEmpty()) {
        CommerceR.string.catalog_commerce_reload_modes
    } else {
        R.string.entry_view_modes
    }
    QuizzButton(onModes, Modifier.fillMaxWidth(), style = QuizzButtonStyle.TONAL) { Text(stringResource(res)) }
}
