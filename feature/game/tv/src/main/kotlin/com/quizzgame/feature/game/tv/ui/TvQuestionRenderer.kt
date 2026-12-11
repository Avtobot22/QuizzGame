package com.quizzgame.feature.game.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.AnswerVisualState
import com.quizzgame.core.designsystem.tv.QuizzTvAnswerSurface
import com.quizzgame.core.designsystem.tv.media.QuizzTvMedia
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.core.ui.LocalQuizzGameColors
import com.quizzgame.core.ui.answerOptionContainer
import com.quizzgame.feature.game.tv.ui.tags.TvGameTags
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.QuestionContent
import com.quizzgame.shared.game.domain.entity.QuestionImage
import com.quizzgame.shared.game.domain.entity.QuestionLayout
import com.quizzgame.shared.game.domain.entity.QuestionOption

@Composable
internal fun TvQuestionRenderer(
    question: QuestionContent,
    options: TvOptionsState,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val panel: @Composable (Modifier) -> Unit = { TvOptions(question, options, onSelect, it) }
    when (question.layout) {
        QuestionLayout.TEXT_GRID, QuestionLayout.STATEMENT, QuestionLayout.COMPARISON -> {
            val maxHeight = if (question.options.size <= 2) 132.dp else 276.dp
            Box(modifier, contentAlignment = Alignment.Center) {
                panel(Modifier.fillMaxWidth().heightIn(max = maxHeight).fillMaxHeight())
            }
        }
        QuestionLayout.IMAGE_HERO, QuestionLayout.IMAGE_CHOICES -> Column(
            modifier,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            question.image?.let { TvQuestionImage(it, Modifier.fillMaxWidth().weight(1f)) }
            panel(Modifier.fillMaxWidth().weight(if (question.layout == QuestionLayout.IMAGE_HERO) 1.1f else 1f))
        }
        QuestionLayout.MEDIA_SPLIT -> Row(modifier, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            TvQuestionImage(requireNotNull(question.image), Modifier.weight(1f).fillMaxSize())
            panel(Modifier.weight(1.25f).fillMaxSize())
        }
    }
}

@Composable
private fun TvOptions(
    question: QuestionContent,
    state: TvOptionsState,
    onSelect: (String) -> Unit,
    modifier: Modifier,
) {
    val first = remember(question.instanceId) { FocusRequester() }
    val columns = if (question.layout == QuestionLayout.TEXT_GRID && question.options.size > 4) 3 else 2
    val rows = question.options.chunked(columns)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { option ->
                    key(option.id) {
                        val focus = if (state.interactive && option == question.options.first()) {
                            Modifier.focusRequester(first)
                        } else {
                            Modifier
                        }
                        TvQuestionOption(
                            option,
                            state,
                            onSelect,
                            Modifier.weight(1f).fillMaxHeight().then(focus),
                        )
                    }
                    if (question.layout == QuestionLayout.COMPARISON && option == row.first()) {
                        Text(
                            stringResource(R.string.game_vs),
                            modifier = Modifier.align(Alignment.CenterVertically),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    TvEntryFocus(first, requested = state.interactive)
}

@Composable
private fun TvQuestionOption(
    option: QuestionOption,
    state: TvOptionsState,
    onSelect: (String) -> Unit,
    modifier: Modifier,
) {
    val visual = when {
        state.correct?.contains(option.id) == true -> AnswerVisualState.CORRECT
        state.correct != null && option.id in state.selected -> AnswerVisualState.WRONG
        option.id in state.selected -> AnswerVisualState.SELECTED
        else -> AnswerVisualState.IDLE
    }
    val colors = LocalQuizzGameColors.current
    QuizzTvAnswerSurface(
        visual,
        modifier.testTag(TvGameTags.ANSWER + option.id),
        onClick = if (state.interactive) ({ onSelect(option.id) }) else null,
        idleContainerColor = colors.answerOptionContainer,
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = if (option.image == null) Arrangement.Center else Arrangement.spacedBy(6.dp),
        ) {
            option.image?.let { TvQuestionImage(it, Modifier.fillMaxWidth().weight(1f)) }
            TvAnswerLabel(option, visual, state.counts[option.id])
        }
    }
}

@Composable
private fun TvAnswerLabel(
    option: QuestionOption,
    visual: AnswerVisualState,
    count: Int?,
) {
    val colors = LocalQuizzGameColors.current
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.sizeIn(minWidth = 36.dp, minHeight = 36.dp)
                .background(colors.scoreHighlight, MaterialTheme.shapes.small)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(option.label, style = MaterialTheme.typography.titleMedium, color = colors.onScoreHighlight)
        }
        option.text?.let {
            Text(it, Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
        }
        if (visual == AnswerVisualState.CORRECT || visual == AnswerVisualState.WRONG) {
            Text(
                if (visual == AnswerVisualState.CORRECT) "✓" else "✕",
                Modifier.clearAndSetSemantics {},
                style = MaterialTheme.typography.titleLarge,
            )
        }
        count?.let { Text(it.toString(), style = MaterialTheme.typography.titleMedium) }
    }
}

@Composable
private fun TvQuestionImage(image: QuestionImage, modifier: Modifier) {
    Box(modifier.clip(MaterialTheme.shapes.large).semantics { contentDescription = image.description }) {
        QuizzTvMedia(image.media, Modifier.fillMaxSize())
    }
}
