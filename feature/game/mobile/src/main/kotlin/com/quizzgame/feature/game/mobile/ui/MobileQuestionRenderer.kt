package com.quizzgame.feature.game.mobile.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.media.QuizzMobileMedia
import com.quizzgame.core.ui.LocalQuizzGameColors
import com.quizzgame.core.ui.answerOptionContainer
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.tokens.QuizzDimensions
import com.quizzgame.feature.game.mobile.ui.tags.MobileGameTags
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.QuestionContent
import com.quizzgame.shared.game.domain.entity.QuestionImage
import com.quizzgame.shared.game.domain.entity.QuestionLayout
import com.quizzgame.shared.game.domain.entity.QuestionOption

@Composable
internal fun MobileQuestionRenderer(
    question: QuestionContent,
    state: MobileOptionsState,
    onSelect: (String) -> Unit,
) {
    question.image?.let {
        val height = when (question.layout) {
            QuestionLayout.IMAGE_HERO -> 190.dp
            QuestionLayout.MEDIA_SPLIT -> 225.dp
            else -> 140.dp
        }
        MobileQuestionImage(it, Modifier.fillMaxWidth().heightIn(min = height, max = height))
    }
    when (question.layout) {
        QuestionLayout.IMAGE_CHOICES, QuestionLayout.STATEMENT -> {
            question.options.chunked(2).forEach { options ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    options.forEach { option ->
                        key(option.id) {
                            MobileQuestionOption(option, state, Modifier.weight(1f), onSelect, compact = true)
                        }
                    }
                }
            }
        }
        else -> question.options.forEach { option ->
            key(option.id) { MobileQuestionOption(option, state, Modifier.fillMaxWidth(), onSelect) }
            if (question.layout == QuestionLayout.COMPARISON && option == question.options.first()) {
                MobileComparisonDivider()
            }
        }
    }
}

@Composable
private fun MobileComparisonDivider() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(Modifier.weight(1f))
        Text(
            stringResource(R.string.game_vs),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
        )
        HorizontalDivider(Modifier.weight(1f))
    }
}

@Composable
private fun MobileQuestionOption(
    option: QuestionOption,
    state: MobileOptionsState,
    modifier: Modifier,
    onSelect: (String) -> Unit,
    compact: Boolean = false,
) {
    val colors = LocalQuizzGameColors.current
    val chosen = option.id in state.chosen
    val correct = state.correct?.contains(option.id) == true
    val wrong = state.correct != null && chosen && !correct
    val (background, content) = when {
        correct -> colors.answerCorrect to colors.onAnswerCorrect
        wrong -> colors.answerWrong to colors.onAnswerWrong
        chosen -> colors.answerSelected to colors.onAnswerSelected
        else -> colors.answerOptionContainer to colors.onAnswerIdle
    }
    val feedback = answerFeedback(correct, wrong)
    val click = if (state.active) Modifier.clickable(role = Role.Button) { onSelect(option.id) } else Modifier
    Surface(
        modifier = modifier
            .heightIn(min = QuizzDimensions.mobileMinTouchDp.dp)
            .testTag(MobileGameTags.ANSWER + option.id)
            .then(click)
            .semantics {
                selected = chosen
                if (feedback != null) stateDescription = feedback
            },
        color = background,
        contentColor = content,
        shape = MaterialTheme.shapes.large,
        border = if (chosen && feedback == null) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Column(
            Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MobileAnswerContent(option, chosen, correct, wrong, compact)
        }
    }
}

@Composable
private fun answerFeedback(correct: Boolean, wrong: Boolean): String? = when {
    correct -> stringResource(com.quizzgame.core.ui.R.string.quizz_answer_correct)
    wrong -> stringResource(com.quizzgame.core.ui.R.string.quizz_answer_wrong)
    else -> null
}

@Composable
private fun MobileAnswerContent(
    option: QuestionOption,
    chosen: Boolean,
    correct: Boolean,
    wrong: Boolean,
    compact: Boolean,
) {
    val colors = LocalQuizzGameColors.current
    option.image?.let {
        MobileQuestionImage(it, Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 100.dp))
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            Modifier.sizeIn(minWidth = 36.dp, minHeight = 36.dp)
                .background(colors.scoreHighlight, MaterialTheme.shapes.small)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(option.label, style = MaterialTheme.typography.titleMedium, color = colors.onScoreHighlight)
        }
        val textStyle = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge
        option.text?.let { Text(it, Modifier.weight(1f), style = textStyle) }
        MobileAnswerMark(chosen, correct, wrong)
    }
}

@Composable
private fun MobileAnswerMark(chosen: Boolean, correct: Boolean, wrong: Boolean) {
    if (!chosen && !correct && !wrong) return
    val content = LocalContentColor.current
    Box(
        Modifier.size(24.dp).border(1.dp, content, CircleShape).clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        when {
            correct -> Icon(painterResource(QuizzStatusIcon.CHECK.resource), null, Modifier.size(17.dp))
            wrong -> Text("×", style = MaterialTheme.typography.titleMedium)
            else -> Box(Modifier.size(8.dp).background(content, CircleShape))
        }
    }
}

@Composable
private fun MobileQuestionImage(image: QuestionImage, modifier: Modifier) {
    Box(modifier.clip(MaterialTheme.shapes.large).semantics { contentDescription = image.description }) {
        QuizzMobileMedia(image.media, Modifier.fillMaxSize())
    }
}
