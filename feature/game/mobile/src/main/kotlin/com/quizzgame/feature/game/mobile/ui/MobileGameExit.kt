package com.quizzgame.feature.game.mobile.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.quizzgame.core.designsystem.mobile.QuizzButton
import com.quizzgame.core.designsystem.mobile.QuizzButtonStyle
import com.quizzgame.core.designsystem.mobile.QuizzConfirmationDialog
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.presentation.GameIntent
import com.quizzgame.shared.game.presentation.GameUiState

@Composable
internal fun MobileGameExit(
    state: GameUiState,
    onHome: () -> Unit,
    dismiss: () -> Unit,
    onIntent: (GameIntent) -> Unit,
) {
    var confirm by remember { mutableStateOf(false) }
    if (confirm) {
        QuizzConfirmationDialog(
            stringResource(R.string.game_leave),
            stringResource(R.string.game_confirm_leave),
            onConfirm = {
                dismiss()
                onIntent(GameIntent.Leave)
            },
            onDismissRequest = dismiss,
            confirmLabel = stringResource(R.string.game_leave),
        )
    } else {
        AlertDialog(
            onDismissRequest = dismiss,
            title = { Text(stringResource(R.string.game_exit_title)) },
            text = {
                QuizzButton({ confirm = true }, style = QuizzButtonStyle.TEXT, enabled = !state.exiting) {
                    Text(stringResource(R.string.game_leave))
                }
            },
            confirmButton = { QuizzButton(onHome) { Text(stringResource(R.string.game_home)) } },
            dismissButton = {
                QuizzButton(dismiss, style = QuizzButtonStyle.TEXT) { Text(stringResource(R.string.game_stay)) }
            },
        )
    }
}
