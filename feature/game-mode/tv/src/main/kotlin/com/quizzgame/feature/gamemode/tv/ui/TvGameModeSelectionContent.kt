package com.quizzgame.feature.gamemode.tv.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.tv.QuizzTvPageHeader
import com.quizzgame.core.designsystem.tv.QuizzTvScreenScaffold
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.core.ui.tokens.QuizzTvLayout
import com.quizzgame.feature.gamemode.tv.R
import com.quizzgame.feature.gamemode.tv.presentation.GameModeSelectionState
import com.quizzgame.feature.gamemode.tv.presentation.TvModeHostState
import com.quizzgame.feature.gamemode.tv.ui.tags.GameModeSelectionTags
import com.quizzgame.shared.catalog.domain.entity.GameMode
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.QuizEntry
import com.quizzgame.shared.quizentry.domain.entity.QuizEntryResult

@Composable
internal fun GameModeSelectionContent(
    state: GameModeSelectionState,
    host: TvModeHostState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onResume: () -> Unit,
    onSelect: (GameMode) -> Unit,
) {
    val title = stringResource(R.string.game_mode_title_modes)
    val quiz = (state.result as? QuizEntryResult.Loaded)?.content
    val focusMode = quiz?.preferredAction(state.selection, host)
    val back = remember { FocusRequester() }
    val action = remember { FocusRequester() }
    TvEntryFocus(back, quiz != null && quiz.modes.isNotEmpty() && focusMode == null && host.activeRoom == null)

    QuizzTvScreenScaffold(topBar = {
        QuizzTvPageHeader(
            title,
            onBack,
            backModifier = Modifier.focusRequester(back).testTag(GameModeSelectionTags.BACK),
        )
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
                    AvailableModes(
                        result.content,
                        ModeActions(host, focusMode, action, onResume, onSelect),
                    )
                }
            }
        }
    }
}

@Composable
private fun AvailableModes(quiz: QuizEntry, actions: ModeActions) {
    BoxWithConstraints(
        Modifier.widthIn(max = 1120.dp).fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = QuizzTvLayout.screenInset.dp, vertical = 16.dp),
    ) {
        if (maxWidth >= 720.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                ModeQuizHeader(quiz, Modifier.weight(0.38f))
                ModeList(quiz, actions, Modifier.weight(0.62f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ModeQuizHeader(quiz)
                ModeList(quiz, actions)
            }
        }
    }
}

@Composable
private fun ModeList(quiz: QuizEntry, actions: ModeActions, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TvModeHostFeedback(actions.host, actions.onResume)
        quiz.modes.forEach { mode ->
            key(mode.id.value) { SelectableMode(quiz.available, mode, actions) }
        }
    }
}

@Composable
private fun SelectableMode(quizAvailable: Boolean, mode: GameMode, actions: ModeActions) {
    val available = quizAvailable && mode.available
    val label = mode.actionLabel(available, actions.host)
    if (label == null) {
        ModeCard(mode, available)
        return
    }
    val preferred = mode.id == actions.preferred
    var placed by remember { mutableStateOf(false) }
    val tag = Modifier.testTag(GameModeSelectionTags.action(mode.id))
    val target = if (preferred) {
        tag.focusRequester(actions.focus).onPlaced { placed = true }
    } else {
        tag
    }
    ModeCard(
        mode,
        available,
        modifier = target,
        actionLabel = if (preferred && actions.host.working) R.string.game_mode_creating else label,
        onClick = { if (!actions.host.working) actions.onSelect(mode) },
    )
    TvEntryFocus(actions.focus, preferred && placed && !actions.host.working)
}

private fun GameMode.actionLabel(available: Boolean, host: TvModeHostState): Int? = when {
    !available -> null
    access.status.needsOffer -> R.string.game_mode_title_offers
    access.status.allowsHost && host.activeRoom == null -> R.string.game_mode_play
    else -> null
}

private fun QuizEntry.preferredAction(selection: GameModeId?, host: TvModeHostState): GameModeId? {
    if (!available) return null
    val choices = modes.filter { it.actionLabel(it.available, host) != null }
    return choices.firstOrNull { it.id == selection }?.id ?: choices.firstOrNull()?.id
}

private class ModeActions(
    val host: TvModeHostState,
    val preferred: GameModeId?,
    val focus: FocusRequester,
    val onResume: () -> Unit,
    val onSelect: (GameMode) -> Unit,
)
