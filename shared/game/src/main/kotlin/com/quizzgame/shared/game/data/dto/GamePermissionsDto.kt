package com.quizzgame.shared.game.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class GamePermissionsDto(
    val canAnswer: Boolean,
    val canAdvance: Boolean,
    val canAbort: Boolean,
    val canReportMediaReady: Boolean,
    val canResume: Boolean = false,
)
