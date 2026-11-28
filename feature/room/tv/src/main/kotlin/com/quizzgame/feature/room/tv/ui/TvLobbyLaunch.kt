package com.quizzgame.feature.room.tv.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import com.quizzgame.core.designsystem.tv.QuizzTvStatusContent
import com.quizzgame.core.designsystem.tv.QuizzTvStatusCopy
import com.quizzgame.core.ui.status.QuizzGameLaunchArtwork
import com.quizzgame.feature.room.tv.R
import com.quizzgame.shared.room.R as RoomR

@Composable
internal fun TvLobbyLaunch(started: Boolean, modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val artworkSize = minOf(192.dp, maxHeight * 0.40f, maxWidth * 0.55f)
        QuizzTvStatusContent(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            artwork = { QuizzGameLaunchArtwork(started, primary, Modifier.size(artworkSize)) },
        ) {
            QuizzTvStatusCopy(
                stringResource(if (started) RoomR.string.room_started else RoomR.string.room_starting),
                stringResource(if (started) R.string.room_started_description else R.string.room_starting_description),
            )
        }
    }
}
