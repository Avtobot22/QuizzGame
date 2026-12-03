package com.quizzgame.feature.gamemode.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.designsystem.mobile.QuizzScreenScaffold
import com.quizzgame.core.designsystem.mobile.QuizzTopBar
import com.quizzgame.feature.gamemode.mobile.R
import com.quizzgame.feature.gamemode.mobile.presentation.GameModeSelectionState
import com.quizzgame.feature.gamemode.mobile.ui.tags.GameModeSelectionTags
import com.quizzgame.shared.catalog.domain.entity.GameMode
import com.quizzgame.shared.catalog.domain.entity.QuizEntry
import com.quizzgame.shared.quizentry.domain.entity.QuizEntryResult

@Composable
internal fun GameModeSelectionContent(
    state: GameModeSelectionState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onSelect: (GameMode) -> Unit,
) {
    val title = stringResource(R.string.game_mode_title_modes)

    QuizzScreenScaffold(topBar = {
        QuizzTopBar(title, onBack = onBack)
    }) { padding ->
        Box(
            Modifier.padding(padding).fillMaxSize().testTag(GameModeSelectionTags.ROOT),
            contentAlignment = Alignment.Center,
        ) {
            when (val result = state.result) {
                null -> ModeSkeleton()
                is QuizEntryResult.Failed -> ModeLoadError(result.failure, onRetry)
                is QuizEntryResult.Loaded -> if (result.content.modes.isEmpty()) {
                    ModeEmpty(onRetry)
                } else {
                    AvailableModes(result.content, onSelect)
                }
            }
        }
    }
}

@Composable
private fun AvailableModes(quiz: QuizEntry, onSelect: (GameMode) -> Unit) {
    Column(
        Modifier.widthIn(max = QuizzMobileLayout.contentWidth).fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = QuizzMobileLayout.pageGutter, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ModeQuizHeader(quiz)
        quiz.modes.forEach { mode ->
            key(mode.id.value) {
                val available = quiz.available && mode.available
                if (available && mode.access.status.needsOffer) {
                    ModeCard(
                        mode,
                        available,
                        Modifier.testTag(GameModeSelectionTags.action(mode.id)),
                        actionLabel = R.string.game_mode_title_offers,
                        onClick = { onSelect(mode) },
                    )
                } else {
                    ModeCard(mode, available)
                }
            }
        }
    }
}
