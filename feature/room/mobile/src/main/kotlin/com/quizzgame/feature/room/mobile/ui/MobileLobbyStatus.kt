package com.quizzgame.feature.room.mobile.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.quizzgame.core.designsystem.mobile.QuizzButton
import com.quizzgame.core.designsystem.mobile.QuizzStatusContent
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.feature.room.mobile.R
import com.quizzgame.feature.room.mobile.presentation.MobileLobbyState
import com.quizzgame.feature.room.mobile.ui.tags.MobileLobbyTags
import com.quizzgame.shared.room.presentation.endDescription
import com.quizzgame.shared.room.presentation.endLabel

@Composable
internal fun MobileLobbyStatus(state: MobileLobbyState, onBack: () -> Unit) {
    val reason = requireNotNull(state.endReason)
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        QuizzStatusContent(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            icon = QuizzStatusIcon.ROOM,
            actions = {
                QuizzButton(onBack, Modifier.fillMaxWidth().testTag(MobileLobbyTags.EXIT)) {
                    Text(stringResource(R.string.room_to_play))
                }
            },
        ) { MobileLobbyStatusCopy(stringResource(reason.endLabel()), stringResource(reason.endDescription())) }
    }
}

@Composable
private fun MobileLobbyStatusCopy(title: String, message: String) {
    Text(
        title,
        Modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
    )
    Text(
        message,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
    )
}
