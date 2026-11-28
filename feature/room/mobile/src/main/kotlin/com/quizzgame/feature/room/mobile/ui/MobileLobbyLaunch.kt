package com.quizzgame.feature.room.mobile.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzStatusContent
import com.quizzgame.core.ui.status.QuizzGameLaunchArtwork
import com.quizzgame.feature.room.mobile.R
import com.quizzgame.shared.room.R as RoomR

@Composable
internal fun MobileLobbyLaunch(
    started: Boolean,
    modifier: Modifier = Modifier,
    actions: (@Composable () -> Unit)? = null,
) {
    val primary = MaterialTheme.colorScheme.primary
    BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val artworkSize = minOf(152.dp, maxHeight * 0.40f, maxWidth * 0.55f)
        QuizzStatusContent(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            actions = actions,
            artwork = { QuizzGameLaunchArtwork(started, primary, Modifier.size(artworkSize)) },
        ) {
            MobileLobbyStatusCopy(
                stringResource(if (started) RoomR.string.room_started else RoomR.string.room_starting),
                stringResource(if (started) R.string.room_started_description else R.string.room_starting_description),
            )
        }
    }
}
