package com.quizzgame.feature.room.tv.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvButton
import com.quizzgame.core.designsystem.tv.QuizzTvButtonStyle
import com.quizzgame.core.designsystem.tv.QuizzTvStatusContent
import com.quizzgame.core.designsystem.tv.QuizzTvStatusCopy
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.feature.room.tv.R
import com.quizzgame.feature.room.tv.presentation.TvLobbyState
import com.quizzgame.shared.room.domain.entity.result.RoomFailureReason
import com.quizzgame.shared.room.presentation.endDescription
import com.quizzgame.shared.room.presentation.endLabel
import com.quizzgame.shared.room.R as RoomR

@Composable
internal fun TvLobbyStatus(state: TvLobbyState, onBack: () -> Unit) {
    val reason = requireNotNull(state.endReason)
    TvLobbyStatusPage(stringResource(reason.endLabel()), stringResource(reason.hostEndDescription()), onBack)
}

@Composable
private fun TvLobbyStatusPage(
    title: String,
    message: String,
    onBack: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        QuizzTvStatusContent(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            icon = QuizzStatusIcon.ROOM,
            actions = {
                QuizzTvButton(onBack, Modifier.focusRequester(focus), style = QuizzTvButtonStyle.SECONDARY) {
                    Text(stringResource(RoomR.string.room_back))
                }
            },
        ) { QuizzTvStatusCopy(title, message) }
    }
    TvEntryFocus(focus)
}

@StringRes
private fun RoomFailureReason.hostEndDescription(): Int = when (this) {
    RoomFailureReason.EXPIRED, RoomFailureReason.INVALID_TOKEN, RoomFailureReason.CLOSED -> R.string.room_create_again
    RoomFailureReason.ACCOUNT_CHANGED -> R.string.room_host_account_changed
    else -> endDescription()
}
