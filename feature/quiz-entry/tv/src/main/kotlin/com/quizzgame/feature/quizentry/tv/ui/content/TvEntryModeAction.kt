package com.quizzgame.feature.quizentry.tv.ui.content

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvButton
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.feature.quizentry.tv.ui.tags.TvQuizEntryTags
import com.quizzgame.shared.catalog.domain.entity.QuizEntry
import com.quizzgame.shared.commerce.R

@Composable
internal fun TvEntryModeAction(entry: QuizEntry, onModes: () -> Unit, modifier: Modifier = Modifier) {
    if (!entry.available) return
    val res = if (entry.modes.isEmpty()) {
        R.string.catalog_commerce_reload_modes
    } else {
        R.string.catalog_commerce_select_mode
    }
    val focus = remember { FocusRequester() }
    QuizzTvButton(onModes, modifier.focusRequester(focus).testTag(TvQuizEntryTags.SELECT_MODE)) {
        Text(stringResource(res))
    }
    TvEntryFocus(focus)
}
