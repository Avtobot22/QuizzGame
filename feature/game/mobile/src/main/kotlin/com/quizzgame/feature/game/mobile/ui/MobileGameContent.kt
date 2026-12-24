package com.quizzgame.feature.game.mobile.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.designsystem.mobile.QuizzScreenScaffold
import com.quizzgame.core.designsystem.mobile.QuizzTopBar
import com.quizzgame.core.designsystem.mobile.media.LocalMobileMediaLoader
import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.presentation.ErrorSurface
import com.quizzgame.core.error.ui.mobile.components.QuizzMobileErrorBanner
import com.quizzgame.core.error.ui.mobile.components.QuizzMobileErrorFullScreen
import com.quizzgame.core.ui.LocalQuizzGameColors
import com.quizzgame.core.ui.QuizzScore
import com.quizzgame.core.ui.rememberScoreProgress
import com.quizzgame.core.ui.tokens.withTabularNumbers
import com.quizzgame.feature.game.mobile.ui.tags.MobileGameTags
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.AnswerInteraction
import com.quizzgame.shared.game.domain.entity.AnswerOutcome
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import com.quizzgame.shared.game.domain.entity.OwnAnswer
import com.quizzgame.shared.game.presentation.GameIntent
import com.quizzgame.shared.game.presentation.GameUiState
import com.quizzgame.shared.game.presentation.connectionError
import com.quizzgame.shared.game.presentation.titleResource

@Composable
internal fun MobileGameContent(state: GameUiState, onHome: () -> Unit, onIntent: (GameIntent) -> Unit) {
    var showExit by remember { mutableStateOf(false) }
    val connectionError = state.connectionError()
    val onExit: () -> Unit = if (connectionError?.surface == ErrorSurface.BLOCKING) onHome else ({ showExit = true })
    BackHandler(onBack = onExit)
    QuizzScreenScaffold(Modifier.testTag(MobileGameTags.ROOT), topBar = {
        val title = state.snapshot?.phase?.takeIf { it.terminal }?.titleResource() ?: R.string.game_title
        QuizzTopBar(stringResource(title), onBack = onExit) {
            state.currentScore?.let { MobileCurrentScore(it, requireNotNull(state.snapshot)) }
        }
    }) { padding ->
        if (connectionError?.surface == ErrorSurface.BLOCKING) {
            QuizzMobileErrorFullScreen(
                connectionError,
                { if (it == ErrorActionKind.RETRY) onIntent(GameIntent.RetryConnection) else onHome() },
                Modifier.padding(padding),
            )
        } else {
            val scroll = key(state.question?.instanceId, state.snapshot?.phase) { rememberScrollState() }
            Column(
                Modifier.padding(padding).fillMaxWidth().verticalScroll(scroll)
                    .padding(horizontal = QuizzMobileLayout.pageGutter, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (connectionError != null) {
                        QuizzMobileErrorBanner(connectionError, { onIntent(GameIntent.RetryConnection) })
                    }
                    MobileGameStatus(state)
                    MobileGameMain(state, onIntent)
                }
            }
        }
    }
    if (showExit && connectionError?.surface != ErrorSurface.BLOCKING) {
        MobileGameExit(state, onHome, { showExit = false }, onIntent)
    }
}

@Composable
private fun MobileCurrentScore(score: Long, snapshot: GameSnapshot) {
    val colors = LocalQuizzGameColors.current
    val award = snapshot.self?.outcome?.points
    QuizzScore(
        score,
        award,
        rememberScoreProgress(snapshot.phaseId, enabled = award != null && award > 0),
        MaterialTheme.typography.titleSmall.copy(color = colors.onScoreHighlight),
        Modifier.widthIn(max = 160.dp).testTag(MobileGameTags.CURRENT_SCORE)
            .background(colors.scoreHighlight, MaterialTheme.shapes.small)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) { stringResource(R.string.game_score, it) }
}

@Composable
private fun MobileGameMain(state: GameUiState, onIntent: (GameIntent) -> Unit) {
    val snapshot = state.snapshot
    val question = state.question
    when {
        snapshot == null -> MobileGameLoading()
        snapshot.phase == GamePhase.WAITING_FOR_HOST -> MobileGameIntermission(state)
        question != null -> key(question.instanceId) { MobileGameQuestion(state, onIntent) }
        else -> MobileGameResults(snapshot)
    }
}

@Composable
private fun MobileGameQuestion(state: GameUiState, onIntent: (GameIntent) -> Unit) {
    val snapshot = requireNotNull(state.snapshot)
    val question = requireNotNull(state.question)
    val loader = LocalMobileMediaLoader.current
    var imageError by remember { mutableStateOf(false) }
    LaunchedEffect(question.instanceId) {
        if (question.images.isNotEmpty()) {
            imageError = loader?.prepareImages(question.images.map { it.media.url }) != true
        }
    }
    if (snapshot.phase in setOf(GamePhase.PREPARING, GamePhase.COUNTDOWN)) {
        MobileGameIntermission(state)
        return
    }
    val gameColors = LocalQuizzGameColors.current
    MobileGameTimer(state, label = stringResource(R.string.game_question, question.index, question.total))
    val outcome = snapshot.self?.outcome
    if (outcome == null && snapshot.phase in setOf(GamePhase.QUESTION_CLOSED, GamePhase.REVEAL)) {
        Text(
            stringResource(snapshot.phase.titleResource()),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleMedium,
        )
    }
    outcome?.let { MobileQuestionOutcome(it, snapshot.self?.answer == OwnAnswer.Missed) }
    Text(
        question.prompt,
        Modifier.fillMaxWidth().background(
            lerp(MaterialTheme.colorScheme.surfaceContainer, gameColors.scoreHighlight, 0.26f),
            MaterialTheme.shapes.large,
        ).padding(horizontal = 16.dp, vertical = 18.dp).semantics { heading() },
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
    )
    if (imageError) Text(stringResource(R.string.game_media_failed), color = MaterialTheme.colorScheme.error)
    val remaining by rememberRemainingGameTime(state.game.anchor, snapshot.timing.deadlineAt)
    val enabled = (remaining ?: 0L) > 0L
    val multi = question.interaction as? AnswerInteraction.MultiChoice
    if (multi != null && state.editable && enabled) {
        Text(
            stringResource(R.string.game_choose, multi.minSelections, multi.maxSelections),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    MobileQuestionRenderer(
        question,
        MobileOptionsState(state.editable && enabled, state.selected, snapshot.reveal, snapshot.self?.playerId),
        { onIntent(GameIntent.Select(snapshot.key, it)) },
    )
    if (snapshot.phase == GamePhase.QUESTION_OPEN) MobileAnswerActions(state, enabled, onIntent)
    snapshot.reveal?.explanation?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
}

@Composable
private fun MobileQuestionOutcome(outcome: AnswerOutcome, missed: Boolean) {
    val colors = LocalQuizzGameColors.current
    val label = when {
        missed -> R.string.game_missed
        outcome.correct -> R.string.game_correct
        else -> R.string.game_incorrect
    }
    FlowRow(
        Modifier.fillMaxWidth().background(colors.scoreHighlight, MaterialTheme.shapes.large)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(label), color = colors.onScoreHighlight, style = MaterialTheme.typography.titleLarge)
        Text(
            stringResource(R.string.game_points, outcome.points),
            color = colors.onScoreHighlight,
            style = MaterialTheme.typography.headlineMedium.withTabularNumbers(),
        )
    }
}
