package com.quizzgame.core.designsystem.tv

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.SelectableSurfaceColors
import androidx.tv.material3.SelectableSurfaceDefaults
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import com.quizzgame.core.ui.LocalQuizzGameColors
import com.quizzgame.core.ui.QuizzGameColors
import com.quizzgame.core.ui.R
import com.quizzgame.core.ui.tokens.QuizzDimensions

@Composable
fun QuizzTvAnswerCard(
    title: String,
    helperText: String,
    state: AnswerVisualState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource? = null,
) {
    QuizzTvAnswerSurface(state, modifier, onClick, interactionSource) {
        AnswerCardContent(title, helperText, state)
    }
}

/** Ответ с произвольным содержимым. Без действия карточка не участвует в D-pad навигации. */
@Composable
fun QuizzTvAnswerSurface(
    state: AnswerVisualState,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    idleContainerColor: Color = Color.Unspecified,
    content: @Composable () -> Unit,
) {
    val game = LocalQuizzGameColors.current
    val background = if (state == AnswerVisualState.IDLE && idleContainerColor != Color.Unspecified) {
        idleContainerColor
    } else {
        game.backgroundFor(state)
    }
    val foreground = game.contentFor(state)
    val feedback = when (state) {
        AnswerVisualState.CORRECT -> stringResource(R.string.quizz_answer_correct)
        AnswerVisualState.WRONG -> stringResource(R.string.quizz_answer_wrong)
        else -> null
    }
    val shape = RoundedCornerShape(16.dp)
    val accessible = modifier.semantics { if (feedback != null) stateDescription = feedback }
    if (onClick == null) {
        Surface(
            modifier = accessible,
            shape = shape,
            colors = SurfaceDefaults.colors(containerColor = background, contentColor = foreground),
        ) { content() }
        return
    }
    Surface(
        selected = state == AnswerVisualState.SELECTED,
        onClick = onClick,
        enabled = state != AnswerVisualState.DISABLED,
        modifier = accessible,
        interactionSource = interactionSource,
        shape = SelectableSurfaceDefaults.shape(shape = shape),
        colors = answerSurfaceColors(background, foreground),
        scale = SelectableSurfaceDefaults.scale(
            focusedScale = QuizzDimensions.tvFocusScaleCard,
            focusedSelectedScale = QuizzDimensions.tvFocusScaleCard,
            focusedDisabledScale = QuizzDimensions.tvFocusScaleCard,
        ),
        border = SelectableSurfaceDefaults.border(
            focusedBorder = Border(BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface), 2.dp, shape),
            selectedBorder = Border(BorderStroke(2.dp, foreground), 0.dp, shape),
        ),
        glow = SelectableSurfaceDefaults.glow(),
    ) {
        content()
    }
}

@Composable
private fun answerSurfaceColors(background: Color, foreground: Color): SelectableSurfaceColors =
    SelectableSurfaceDefaults.colors(
        containerColor = background,
        contentColor = foreground,
        focusedContainerColor = lerp(background, MaterialTheme.colorScheme.onSurface, 0.12f),
        focusedContentColor = foreground,
        pressedContainerColor = background,
        pressedContentColor = foreground,
        selectedContainerColor = background,
        selectedContentColor = foreground,
        focusedSelectedContainerColor = lerp(background, MaterialTheme.colorScheme.onSurface, 0.12f),
        focusedSelectedContentColor = foreground,
        pressedSelectedContainerColor = background,
        pressedSelectedContentColor = foreground,
        disabledContainerColor = background,
        disabledContentColor = foreground,
    )

private fun QuizzGameColors.backgroundFor(state: AnswerVisualState) = when (state) {
    AnswerVisualState.CORRECT -> answerCorrect
    AnswerVisualState.WRONG -> answerWrong
    AnswerVisualState.SELECTED -> answerSelected
    AnswerVisualState.IDLE, AnswerVisualState.DISABLED -> answerIdle
}

private fun QuizzGameColors.contentFor(state: AnswerVisualState) = when (state) {
    AnswerVisualState.CORRECT -> onAnswerCorrect
    AnswerVisualState.WRONG -> onAnswerWrong
    AnswerVisualState.SELECTED -> onAnswerSelected
    AnswerVisualState.IDLE, AnswerVisualState.DISABLED -> onAnswerIdle
}

@Composable
private fun AnswerCardContent(title: String, helperText: String, state: AnswerVisualState) {
    Column(
        Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, style = TvComponentType.answerTitle)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state == AnswerVisualState.CORRECT || state == AnswerVisualState.WRONG) {
                Text(
                    if (state == AnswerVisualState.CORRECT) "✓" else "✕",
                    modifier = Modifier.clearAndSetSemantics {},
                    style = TvComponentType.answerHelper,
                )
            }
            Text(helperText, style = TvComponentType.answerHelper)
        }
    }
}
