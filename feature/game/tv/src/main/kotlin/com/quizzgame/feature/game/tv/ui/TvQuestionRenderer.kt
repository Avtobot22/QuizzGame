package com.quizzgame.feature.game.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.AnswerVisualState
import com.quizzgame.core.designsystem.tv.QuizzTvAnswerSurface
import com.quizzgame.core.designsystem.tv.media.QuizzTvMedia
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.core.ui.LocalQuizzGameColors
import com.quizzgame.core.ui.answerOptionContainer
import com.quizzgame.core.ui.quizzAnswerBackdrop
import com.quizzgame.core.ui.status.QuizzStatusIcon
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
            panel(modifier)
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
                            featured = question.options.size == 2 && question.images.isEmpty(),
                            modifier = Modifier.weight(1f).fillMaxHeight().then(focus),
                        )
                    }
                    if (question.layout == QuestionLayout.COMPARISON && option == row.first()) {
                        Text(
                            stringResource(R.string.game_vs),
                            modifier = Modifier.align(Alignment.CenterVertically)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                .padding(10.dp),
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
    featured: Boolean,
    modifier: Modifier,
) {
    val visual = when {
        state.reveal?.correctOptionIds?.contains(option.id) == true -> AnswerVisualState.CORRECT
        state.reveal != null && option.id in state.selected -> AnswerVisualState.WRONG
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
        TvAnswerContent(option, state, visual, featured)
    }
}

@Composable
private fun TvAnswerContent(
    option: QuestionOption,
    state: TvOptionsState,
    visual: AnswerVisualState,
    featured: Boolean,
) {
    val accent = if (visual == AnswerVisualState.IDLE) {
        LocalQuizzGameColors.current.onScoreHighlight
    } else {
        LocalContentColor.current
    }
    BoxWithConstraints(
        Modifier.fillMaxSize().quizzAnswerBackdrop(accent).padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        val votes = state.reveal?.distribution?.containsKey(option.id) == true
        val stacked = option.image == null && fitsStackedAnswer(option, constraints, votes, featured)
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            option.image?.let { TvQuestionImage(it, Modifier.fillMaxWidth().weight(1f)) }
            if (stacked) {
                TvOptionBadge(option.label, large = featured)
                option.text?.let {
                    Text(
                        it,
                        Modifier.padding(vertical = if (featured) 8.dp else 0.dp),
                        textAlign = TextAlign.Center,
                        style = answerStyle(featured),
                    )
                }
            } else {
                TvCompactAnswer(option, visual)
            }
            state.reveal?.let { TvVoteLine(it, option.id) }
        }
        if (stacked) Box(Modifier.align(Alignment.TopEnd)) { TvAnswerMark(visual) }
    }
}

@Composable
private fun answerStyle(large: Boolean) = if (large) {
    MaterialTheme.typography.displaySmall
} else {
    MaterialTheme.typography.headlineSmall
}

@Composable
private fun fitsStackedAnswer(
    option: QuestionOption,
    space: Constraints,
    votes: Boolean,
    large: Boolean,
): Boolean {
    val style = answerStyle(large)
    val measurer = rememberTextMeasurer()
    val bounds = Constraints(maxWidth = space.maxWidth)
    val textHeight = measurer.measure(option.text.orEmpty(), style, constraints = bounds).size.height
    val reserved = if (large) 84.dp else 40.dp
    val voteHeight = if (votes) 30.dp else 0.dp
    return with(LocalDensity.current) { textHeight + (reserved + voteHeight).roundToPx() <= space.maxHeight }
}

@Composable
private fun TvCompactAnswer(option: QuestionOption, visual: AnswerVisualState) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        TvOptionBadge(option.label, large = false)
        option.text?.let {
            Text(it, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.titleLarge)
        }
        TvAnswerMark(visual)
    }
}

@Composable
private fun TvOptionBadge(label: String, large: Boolean) {
    val colors = LocalQuizzGameColors.current
    Box(
        Modifier.size(if (large) 64.dp else 36.dp)
            .background(colors.scoreHighlight, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = if (large) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.titleMedium,
            color = colors.onScoreHighlight,
        )
    }
}

@Composable
private fun TvAnswerMark(visual: AnswerVisualState) {
    val correct = visual == AnswerVisualState.CORRECT
    if (!correct && visual != AnswerVisualState.WRONG) return
    val colors = LocalQuizzGameColors.current
    val ink = if (correct) colors.onAnswerCorrect else colors.onAnswerWrong
    val fill = if (correct) colors.answerCorrect else colors.answerWrong
    Box(Modifier.size(42.dp).background(ink, CircleShape), contentAlignment = Alignment.Center) {
        if (correct) {
            Icon(painterResource(QuizzStatusIcon.CHECK.resource), null, Modifier.size(36.dp), tint = fill)
        } else {
            Text("×", color = fill, style = MaterialTheme.typography.headlineLarge)
        }
    }
}

@Composable
private fun TvQuestionImage(image: QuestionImage, modifier: Modifier) {
    Box(modifier.clip(MaterialTheme.shapes.large).semantics { contentDescription = image.description }) {
        QuizzTvMedia(image.media, Modifier.fillMaxSize())
    }
}
