package com.quizzgame.feature.game.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quizzgame.core.designsystem.mobile.QuizzButton
import com.quizzgame.core.designsystem.mobile.QuizzButtonStyle
import com.quizzgame.core.designsystem.mobile.QuizzConfirmationDialog
import com.quizzgame.core.designsystem.mobile.QuizzMobileFact
import com.quizzgame.core.designsystem.mobile.quizzMobileHighlight
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.feature.game.mobile.ui.tags.MobileGameTags
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.ActiveGameState
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.presentation.ActiveGameBannerViewModel
import com.quizzgame.shared.game.presentation.ActiveGameExit
import com.quizzgame.shared.game.presentation.membershipOrNull
import com.quizzgame.shared.game.presentation.statusResource

@Composable
fun MobileActiveGameBanner(
    openLobby: (String) -> Unit,
    openGame: (GameId) -> Unit,
    modifier: Modifier = Modifier,
    emptyContent: @Composable () -> Unit = {},
) {
    val model: ActiveGameBannerViewModel = hiltViewModel()
    val state by model.game.collectAsStateWithLifecycle()
    val exit by model.exit.collectAsStateWithLifecycle()
    if (state == ActiveGameState.None) {
        emptyContent()
        return
    }
    MobileActiveGameBannerContent(state, exit, modifier, onOpen = {
        when (val active = state) {
            is ActiveGameState.Lobby -> openLobby(active.membership.roomId.toString())
            is ActiveGameState.Committed -> openGame(active.game)
            else -> model.retry()
        }
    }, onExit = { state.membershipOrNull?.let { model.exit(it) } })
    if (state is ActiveGameState.Failed) emptyContent()
}

@Composable
internal fun MobileActiveGameBannerContent(
    state: ActiveGameState,
    exit: ActiveGameExit,
    modifier: Modifier,
    onOpen: () -> Unit,
    onExit: () -> Unit,
) {
    if (state == ActiveGameState.None) return
    var confirm by remember(state.membershipOrNull?.roomId) { mutableStateOf(false) }
    val active = state as? ActiveGameState.Committed
    val summary = active?.summary
    val entry = active?.entry ?: (state as? ActiveGameState.Lobby)?.entry
    Column(
        modifier.fillMaxWidth().testTag(MobileGameTags.BANNER).quizzMobileHighlight().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val title = summary?.title ?: entry?.title
            Text(
                stringResource(state.statusResource()),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
            )
            if (title != null) {
                Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
            }
            if (summary != null) {
                val index = summary.questionIndex
                val count = summary.questionCount
                if (index != null && count != null) Text(stringResource(R.string.game_question, index, count))
                MobileSummaryFacts(summary.selfScore, summary.selfRank)
            }
            if (exit.failure != null) {
                Text(
                    stringResource(R.string.game_exit_unknown),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        MobileBannerActions(state, exit.pending, onOpen) { confirm = true }
    }
    if (confirm) {
        QuizzConfirmationDialog(
            stringResource(R.string.game_leave),
            stringResource(R.string.game_confirm_leave),
            onConfirm = {
                confirm = false
                onExit()
            },
            onDismissRequest = { confirm = false },
            confirmLabel = stringResource(R.string.game_leave),
        )
    }
}

@Composable
private fun MobileSummaryFacts(score: Long?, rank: Int?) {
    if (score == null && rank == null) return
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        score?.let { QuizzMobileFact(QuizzStatusIcon.TURBO.resource, stringResource(R.string.game_score, it)) }
        rank?.let { QuizzMobileFact(QuizzStatusIcon.TOURNAMENT.resource, stringResource(R.string.game_rank, it)) }
    }
}

@Composable
private fun MobileBannerActions(state: ActiveGameState, pending: Boolean, open: () -> Unit, exit: () -> Unit) {
    val action = when (state) {
        is ActiveGameState.Lobby -> R.string.game_return_room
        is ActiveGameState.Finished -> R.string.game_view_results
        is ActiveGameState.Committed -> R.string.game_return_game
        is ActiveGameState.Reconnecting, is ActiveGameState.Failed -> R.string.game_retry
        else -> null
    }
    if (action != null) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            QuizzButton(open, Modifier.fillMaxWidth(), enabled = !pending) { Text(stringResource(action)) }
            if (state.membershipOrNull != null) {
                QuizzButton(exit, Modifier.fillMaxWidth(), style = QuizzButtonStyle.TEXT, enabled = !pending) {
                    Text(stringResource(R.string.game_leave))
                }
            }
        }
    }
}
