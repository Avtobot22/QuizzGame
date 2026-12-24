package com.quizzgame.feature.game.tv.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvButton
import com.quizzgame.core.designsystem.tv.QuizzTvButtonStyle
import com.quizzgame.core.designsystem.tv.QuizzTvConfirmationDialog
import com.quizzgame.core.designsystem.tv.QuizzTvPanel
import com.quizzgame.core.designsystem.tv.media.QuizzTvMedia
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.feature.game.tv.ui.tags.TvGameTags
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.ActiveGameState
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.presentation.ActiveGameBannerViewModel
import com.quizzgame.shared.game.presentation.ActiveGameExit
import com.quizzgame.shared.game.presentation.membershipOrNull
import com.quizzgame.shared.game.presentation.modeTitleResource
import com.quizzgame.shared.game.presentation.statusResource
import java.time.Instant

@Composable
fun TvActiveGameBanner(
    onLobby: (String) -> Unit,
    onGame: (GameId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val model: ActiveGameBannerViewModel = hiltViewModel()
    val state by model.game.collectAsStateWithLifecycle()
    val exit by model.exit.collectAsStateWithLifecycle()
    val cover = rememberGameCover((state as? ActiveGameState.Committed)?.entry?.id)
    TvActiveGameBannerContent(state, exit, cover, modifier, model::retry, onOpen = {
        when (val active = state) {
            is ActiveGameState.Lobby -> onLobby(active.membership.roomId.toString())
            is ActiveGameState.Committed -> onGame(active.game)
            else -> model.retry()
        }
    }, onExit = {
        val abort = if (state is ActiveGameState.Finished) null else (state as? ActiveGameState.Committed)?.game
        state.membershipOrNull?.let { model.exit(it, abort) }
    })
}

@Composable
internal fun TvActiveGameBannerContent(
    state: ActiveGameState,
    exit: ActiveGameExit,
    cover: MediaSpec?,
    modifier: Modifier,
    onRetry: () -> Unit,
    onOpen: () -> Unit,
    onExit: () -> Unit,
) {
    if (state == ActiveGameState.None) return
    var confirm by remember(state.membershipOrNull?.roomId) { mutableStateOf(false) }
    val exitLabel = if (state is ActiveGameState.Finished || state is ActiveGameState.Lobby) {
        R.string.game_close
    } else {
        R.string.game_end
    }
    QuizzTvPanel(PaddingValues(14.dp), 8.dp, modifier.fillMaxWidth().testTag(TvGameTags.BANNER)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            cover?.let { QuizzTvMedia(it, Modifier.size(width = 108.dp, height = 60.dp), cropToFill = true) }
            TvBannerDetails(state, exit.failure != null, Modifier.weight(1f))
            TvBannerActions(state, exit.pending, exitLabel, onRetry, onOpen) { confirm = true }
        }
    }
    if (confirm) {
        QuizzTvConfirmationDialog(
            stringResource(exitLabel),
            stringResource(
                if (exitLabel == R.string.game_end) R.string.game_confirm_end else R.string.game_confirm_leave,
            ),
            onConfirm = {
                confirm = false
                onExit()
            },
            onDismissRequest = { confirm = false },
            confirmLabel = stringResource(exitLabel),
        )
    }
}

@Composable
private fun TvBannerDetails(state: ActiveGameState, failure: Boolean, modifier: Modifier) {
    val game = state as? ActiveGameState.Committed
    val summary = game?.summary
    val entry = game?.entry ?: (state as? ActiveGameState.Lobby)?.entry
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        val title = summary?.title ?: entry?.title
        Text(
            stringResource(state.statusResource()),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelLarge,
        )
        if (title != null) {
            Text(
                title,
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (summary != null) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                game.modeId?.modeTitleResource()?.let { Text(stringResource(it)) }
                Text(stringResource(R.string.game_players, summary.playerCount))
                val index = summary.questionIndex
                val total = summary.questionCount
                if (index != null && total != null) Text(stringResource(R.string.game_question, index, total))
            }
            summary.reconnectDeadline?.let {
                Text(stringResource(R.string.game_return_deadline, it.localTimeLabel()))
            }
        }
        if (failure) Text(stringResource(R.string.game_exit_unknown), color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun TvBannerActions(
    state: ActiveGameState,
    pending: Boolean,
    exitLabel: Int,
    retry: () -> Unit,
    open: () -> Unit,
    exit: () -> Unit,
) {
    val label = when (state) {
        is ActiveGameState.Lobby -> R.string.game_return_room
        is ActiveGameState.Finished -> R.string.game_view_results
        is ActiveGameState.Committed -> R.string.game_resume
        else -> null
    }
    if (label != null) {
        QuizzTvButton(open, enabled = !pending) { Text(stringResource(label)) }
        QuizzTvButton(
            exit,
            style = QuizzTvButtonStyle.SECONDARY,
            enabled = !pending,
        ) { Text(stringResource(exitLabel)) }
    } else if (state is ActiveGameState.Reconnecting || state is ActiveGameState.Failed) {
        QuizzTvButton(retry, style = QuizzTvButtonStyle.SECONDARY) { Text(stringResource(R.string.game_retry)) }
    }
}

private fun Instant.localTimeLabel(): String = java.time.format.DateTimeFormatter.ofLocalizedTime(
    java.time.format.FormatStyle.SHORT,
)
    .withZone(java.time.ZoneId.systemDefault()).format(this)
