package com.quizzgame.feature.game.tv.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvButton
import com.quizzgame.core.designsystem.tv.QuizzTvButtonStyle
import com.quizzgame.core.designsystem.tv.QuizzTvScreenScaffold
import com.quizzgame.core.designsystem.tv.media.LocalTvMediaLoader
import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.presentation.ErrorSurface
import com.quizzgame.core.error.ui.tv.components.QuizzTvErrorBanner
import com.quizzgame.core.error.ui.tv.components.QuizzTvErrorFullScreen
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.core.ui.LocalQuizzGameColors
import com.quizzgame.core.ui.QuizzScore
import com.quizzgame.core.ui.rememberScoreProgress
import com.quizzgame.core.ui.tokens.QuizzTvLayout
import com.quizzgame.core.ui.tokens.withTabularNumbers
import com.quizzgame.feature.game.tv.ui.tags.TvGameTags
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import com.quizzgame.shared.game.domain.entity.InputTopology
import com.quizzgame.shared.game.presentation.GameIntent
import com.quizzgame.shared.game.presentation.GameUiState
import com.quizzgame.shared.game.presentation.connectionError
import com.quizzgame.shared.game.presentation.titleResource
import com.quizzgame.core.ui.R as UiR

@Composable
internal fun TvGameContent(state: GameUiState, onHome: () -> Unit, onIntent: (GameIntent) -> Unit) {
    val back = remember { FocusRequester() }
    val resume = remember { FocusRequester() }
    val resumeAvailable = state.canResumeFromPause
    var showExit by remember { mutableStateOf(false) }
    val connectionError = state.connectionError()
    val blocking = connectionError?.surface == ErrorSurface.BLOCKING
    val onExit = { showExit = true }
    BackHandler(onBack = if (blocking) onHome else onExit)
    QuizzTvScreenScaffold(Modifier.testTag(TvGameTags.ROOT)) {
        if (blocking) {
            QuizzTvErrorFullScreen(
                connectionError,
                onAction = { if (it == ErrorActionKind.RETRY) onIntent(GameIntent.RetryConnection) else onHome() },
            )
        } else {
            Column(
                Modifier.fillMaxSize().padding(QuizzTvLayout.screenInset.dp, QuizzTvLayout.verticalInset.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TvGameHeader(state, back, resume.takeIf { resumeAvailable }, onExit)
                if (connectionError != null) {
                    QuizzTvErrorBanner(
                        connectionError,
                        { onIntent(GameIntent.RetryConnection) },
                        preferInlineActions = true,
                    )
                }
                TvGameMain(state, onIntent, back, resume, Modifier.weight(1f).fillMaxWidth())
                if (state.snapshot?.phase != GamePhase.WAITING_FOR_HOST) TvGameActions(state, onIntent)
            }
        }
    }
    if (!blocking) {
        TvEntryFocus(back, requested = !state.editable && !resumeAvailable)
    }
    if (showExit && !blocking) TvGameExit(state, back, onHome, { showExit = false }, onIntent)
}

@Composable
private fun TvGameHeader(state: GameUiState, back: FocusRequester, resume: FocusRequester?, onExit: () -> Unit) {
    val snapshot = state.snapshot
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuizzTvButton(
            onExit,
            Modifier.testTag(TvGameTags.HOME).focusRequester(back)
                .focusProperties { down = resume ?: FocusRequester.Default },
            style = QuizzTvButtonStyle.SECONDARY,
        ) {
            Icon(
                painterResource(UiR.drawable.ic_quizz_home),
                contentDescription = stringResource(R.string.game_home),
                modifier = Modifier.size(22.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            val question = state.question
            val title = when {
                question != null -> stringResource(R.string.game_question, question.index, question.total)
                snapshot?.phase?.terminal == true -> stringResource(snapshot.phase.titleResource())
                else -> stringResource(R.string.game_title)
            }
            Text(title, style = MaterialTheme.typography.titleLarge)
            val status = when {
                question == null || snapshot == null -> null
                snapshot.phase == GamePhase.QUESTION_OPEN && snapshot.rules.inputTopology == InputTopology.PHONES ->
                    R.string.game_choose_on_phone
                snapshot.phase in setOf(GamePhase.QUESTION_CLOSED, GamePhase.REVEAL) -> snapshot.phase.titleResource()
                else -> null
            }
            if (status != null) {
                Text(
                    stringResource(status),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        TvVoteDetails(snapshot)
        state.currentScore?.let { TvCurrentScore(it, requireNotNull(state.snapshot)) }
        if (snapshot?.phase == GamePhase.QUESTION_OPEN) TvGameTimer(state)
    }
}

@Composable
private fun TvCurrentScore(score: Long, snapshot: GameSnapshot) {
    snapshot.self?.outcome?.let {
        Text(
            stringResource(R.string.game_points, it.points),
            color = LocalQuizzGameColors.current.answerCorrect,
            style = MaterialTheme.typography.headlineSmall.withTabularNumbers(),
        )
    }
    val colors = LocalQuizzGameColors.current
    val award = snapshot.self?.outcome?.points
    QuizzScore(
        score,
        award,
        rememberScoreProgress(snapshot.phaseId, enabled = award != null && award > 0),
        MaterialTheme.typography.titleLarge.copy(color = colors.onScoreHighlight),
        Modifier.testTag(TvGameTags.CURRENT_SCORE)
            .background(colors.scoreHighlight, MaterialTheme.shapes.medium)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) { stringResource(R.string.game_score, it) }
}

@Composable
private fun TvGameMain(
    state: GameUiState,
    onIntent: (GameIntent) -> Unit,
    back: FocusRequester,
    resume: FocusRequester,
    modifier: Modifier,
) {
    val snapshot = state.snapshot
    val question = state.question
    when {
        snapshot == null -> TvGameLoading(modifier)
        snapshot.phase == GamePhase.WAITING_FOR_HOST -> TvGamePause(state, onIntent, back, resume, modifier)
        question != null -> key(question.instanceId) { TvGameQuestion(state, onIntent, back, modifier) }
        else -> TvGameResults(snapshot, modifier)
    }
}

@Composable
private fun TvGameQuestion(
    state: GameUiState,
    onIntent: (GameIntent) -> Unit,
    back: FocusRequester,
    modifier: Modifier,
) {
    val question = requireNotNull(state.question)
    val ready = tvMediaReady(state, onIntent)
    if (state.snapshot?.phase in setOf(GamePhase.PREPARING, GamePhase.COUNTDOWN)) {
        TvGameIntermission(state, modifier, mediaReady = ready)
        return
    }
    val gameColors = LocalQuizzGameColors.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            question.prompt,
            Modifier.fillMaxWidth()
                .background(gameColors.scoreHighlight, MaterialTheme.shapes.large)
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .semantics { heading() },
            color = gameColors.onScoreHighlight,
            style = MaterialTheme.typography.headlineMedium,
        )
        if (!ready) Text(stringResource(R.string.game_media_failed), color = MaterialTheme.colorScheme.error)
        TvQuestionAnswerArea(state, onIntent, back, Modifier.weight(1f).fillMaxWidth())
        state.snapshot?.reveal?.explanation?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
    }
}

@Composable
private fun TvQuestionAnswerArea(
    state: GameUiState,
    onIntent: (GameIntent) -> Unit,
    back: FocusRequester,
    modifier: Modifier,
) {
    val remaining by rememberRemainingGameTime(state.game.anchor, state.snapshot?.timing?.deadlineAt)
    val snapshot = state.snapshot ?: return
    TvEntryFocus(back, requested = state.editable && remaining == 0L)
    val options = TvOptionsState(
        state.editable && (remaining ?: 0L) > 0L,
        state.selected,
        snapshot.reveal,
    )
    TvQuestionRenderer(
        requireNotNull(state.question),
        options,
        { onIntent(GameIntent.Select(snapshot.key, it)) },
        modifier,
    )
}

@Composable
private fun tvMediaReady(state: GameUiState, onIntent: (GameIntent) -> Unit): Boolean {
    val snapshot = requireNotNull(state.snapshot)
    val images = snapshot.question?.images.orEmpty()
    val loader = LocalTvMediaLoader.current
    var ready by remember(snapshot.question?.instanceId) { mutableStateOf(true) }
    val permitted = state.game.interactive && state.game.presenceReady && snapshot.permissions.canReportMediaReady
    LaunchedEffect(snapshot.phaseId, permitted) {
        if (permitted) {
            ready = images.isEmpty() || loader?.prepareImages(images.map { it.media.url }) == true
            if (ready) onIntent(GameIntent.Command(snapshot.key, GameCommand.MEDIA_READY))
        }
    }
    return ready
}
