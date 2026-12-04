package com.quizzgame.feature.quizentry.tv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.quizzgame.core.designsystem.tv.QuizzTvBackButton
import com.quizzgame.core.navigation.focus.TvEntryFocus

@Composable
internal fun TvQuizEntryBack(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    requestFocus: Boolean = true,
) {
    val focus = remember { FocusRequester() }
    QuizzTvBackButton(onBack, modifier.focusRequester(focus))
    TvEntryFocus(focus, requestFocus)
}
