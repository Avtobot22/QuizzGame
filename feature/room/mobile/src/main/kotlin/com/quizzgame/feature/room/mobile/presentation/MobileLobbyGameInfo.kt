package com.quizzgame.feature.room.mobile.presentation

import com.quizzgame.core.media.MediaSpec

internal data class MobileLobbyGameInfo(
    val description: String?,
    val questionCount: Int?,
    val durationSeconds: Int?,
    val cover: MediaSpec? = null,
)
