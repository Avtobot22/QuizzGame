package com.quizzgame.feature.game.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.quizzgame.core.designsystem.mobile.QuizzButton
import com.quizzgame.core.designsystem.mobile.QuizzButtonStyle
import com.quizzgame.core.designsystem.mobile.QuizzConfirmationDialog
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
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
        Dialog(onDismissRequest = dismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(
                Modifier.padding(horizontal = 28.dp).widthIn(max = QuizzMobileLayout.dialogWidth).fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Column(
                    Modifier.padding(24.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(stringResource(R.string.game_exit_title), style = MaterialTheme.typography.headlineSmall)
                    Text(
                        stringResource(R.string.game_exit_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    QuizzButton(dismiss, Modifier.fillMaxWidth()) { Text(stringResource(R.string.game_stay)) }
                    QuizzButton(onHome, Modifier.fillMaxWidth(), style = QuizzButtonStyle.TONAL) {
                        Text(stringResource(R.string.game_home))
                    }
                    QuizzButton(
                        { confirm = true },
                        Modifier.fillMaxWidth(),
                        style = QuizzButtonStyle.TEXT,
                        enabled = !state.exiting,
                    ) {
                        val color = if (state.exiting) LocalContentColor.current else MaterialTheme.colorScheme.error
                        Text(stringResource(R.string.game_leave), color = color)
                    }
                }
            }
        }
    }
}
