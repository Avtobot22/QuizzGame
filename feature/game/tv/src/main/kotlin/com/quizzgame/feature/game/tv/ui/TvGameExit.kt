package com.quizzgame.feature.game.tv.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvButton
import com.quizzgame.core.designsystem.tv.QuizzTvButtonStyle
import com.quizzgame.core.designsystem.tv.QuizzTvConfirmationDialog
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.GameCommand
import com.quizzgame.shared.game.presentation.GameIntent
import com.quizzgame.shared.game.presentation.GameUiState

@Composable
internal fun TvGameExit(
    state: GameUiState,
    returnFocus: FocusRequester,
    onHome: () -> Unit,
    dismiss: () -> Unit,
    onIntent: (GameIntent) -> Unit,
) {
    val stay = remember { FocusRequester() }
    var confirm by remember(state.snapshot?.phase?.terminal) { mutableStateOf(false) }
    val terminal = state.snapshot?.phase?.terminal == true
    val finishLabel = if (terminal) R.string.game_close else R.string.game_end
    val snapshot = state.snapshot
    val abort = snapshot?.permissions?.canAbort == true && state.hostReady
    val canFinish = terminal || abort
    if (confirm && snapshot != null && canFinish) {
        QuizzTvConfirmationDialog(
            stringResource(finishLabel),
            stringResource(if (terminal) R.string.game_confirm_leave else R.string.game_confirm_end),
            onConfirm = {
                dismiss()
                onIntent(if (terminal) GameIntent.Close else GameIntent.Command(snapshot.key, GameCommand.ABORT))
            },
            onDismissRequest = dismiss,
            confirmLabel = stringResource(finishLabel),
            returnFocusRequester = returnFocus,
        )
    } else {
        Dialog(onDismissRequest = dismiss) {
            Surface(Modifier.widthIn(max = 460.dp), shape = MaterialTheme.shapes.extraLarge) {
                Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.game_exit_title), style = MaterialTheme.typography.titleLarge)
                    Text(stringResource(R.string.game_exit_hint))
                    QuizzTvButton({
                        dismiss()
                        returnFocus.requestFocus()
                    }, Modifier.focusRequester(stay)) {
                        Text(stringResource(R.string.game_stay))
                    }
                    QuizzTvButton(
                        onHome,
                        style = QuizzTvButtonStyle.SECONDARY,
                    ) { Text(stringResource(R.string.game_home)) }
                    if (canFinish) {
                        QuizzTvButton({ confirm = true }, style = QuizzTvButtonStyle.SECONDARY) {
                            Text(stringResource(finishLabel))
                        }
                    }
                }
            }
            TvEntryFocus(stay)
        }
    }
}
