package com.quizzgame.feature.game.mobile.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzLabeledDivider
import com.quizzgame.core.designsystem.mobile.media.QuizzMobileMedia
import com.quizzgame.core.ui.LocalQuizzGameColors
import com.quizzgame.core.ui.answerOptionContainer
import com.quizzgame.core.ui.quizzAnswerBackdrop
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
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    options.forEach { option ->
                        key(option.id) {
                            MobileQuestionOption(
                                option,
                                state,
                                Modifier.weight(1f).fillMaxHeight(),
                                onSelect,
                                compact = true,
                                duel = question.layout == QuestionLayout.STATEMENT,
                            )
                        }
                    }
                }
            }
        }
        else -> question.options.forEach { option ->
            key(option.id) {
                MobileQuestionOption(
                    option,
                    state,
                    Modifier.fillMaxWidth(),
                    onSelect,
                    duel = question.layout == QuestionLayout.COMPARISON,
                )
            }
            if (question.layout == QuestionLayout.COMPARISON && option == question.options.first()) {
                QuizzLabeledDivider(stringResource(R.string.game_vs), Modifier.padding(horizontal = 16.dp))
            }
        }
    }
}

@Composable
private fun MobileQuestionOption(
    option: QuestionOption,
    state: MobileOptionsState,
    modifier: Modifier,
    onSelect: (String) -> Unit,
    compact: Boolean = false,
    duel: Boolean = false,
) {
    val colors = LocalQuizzGameColors.current
    val chosen = option.id in state.chosen
    val correct = state.reveal?.correctOptionIds?.contains(option.id) == true
    val wrong = state.reveal != null && chosen && !correct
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
            Modifier.fillMaxWidth()
                .heightIn(min = if (duel) 132.dp else 84.dp)
                .quizzAnswerBackdrop(content)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MobileAnswerContent(option, chosen, correct, wrong, compact, duel)
            MobileVoteLine(state, option.id)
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
    duel: Boolean,
) {
    val colors = LocalQuizzGameColors.current
    option.image?.let {
        MobileQuestionImage(it, Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 100.dp))
    }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(if (duel) 44.dp else 32.dp).background(colors.scoreHighlight, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                option.label,
                style = if (duel) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                color = colors.onScoreHighlight,
            )
        }
        Box(Modifier.align(Alignment.CenterEnd)) { MobileAnswerMark(chosen, correct, wrong) }
    }
    val textStyle = when {
        duel -> MaterialTheme.typography.headlineSmall
        compact -> MaterialTheme.typography.titleMedium
        else -> MaterialTheme.typography.titleLarge
    }
    option.text?.let { Text(it, textAlign = TextAlign.Center, style = textStyle) }
}

@Composable
private fun MobileVoteLine(state: MobileOptionsState, optionId: String) {
    val reveal = state.reveal ?: return
    val count = reveal.distribution[optionId] ?: return
    val voters = reveal.voters[optionId].orEmpty().sortedByDescending { it.playerId == state.playerId }
    FlowRow(
        Modifier.fillMaxWidth().testTag(MobileGameTags.VOTES + optionId),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.game_vote_count, count),
            Modifier.background(LocalContentColor.current.copy(alpha = 0.1f), CircleShape)
                .padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelLarge,
        )
        if (voters.isNotEmpty()) {
            val names = voters.map {
                if (it.playerId == state.playerId) stringResource(R.string.game_own_name, it.name) else it.name
            }
            Text(names.joinToString(), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun MobileAnswerMark(chosen: Boolean, correct: Boolean, wrong: Boolean) {
    if (!chosen && !correct && !wrong) return
    val content = LocalContentColor.current
    Box(
        Modifier.size(30.dp).border(1.dp, content, CircleShape).clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        when {
            correct -> Icon(painterResource(QuizzStatusIcon.CHECK.resource), null, Modifier.size(24.dp))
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
