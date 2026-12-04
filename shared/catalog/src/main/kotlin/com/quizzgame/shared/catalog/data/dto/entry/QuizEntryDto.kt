package com.quizzgame.shared.catalog.data.dto.entry

import com.quizzgame.core.media.data.dto.ColorDto
import com.quizzgame.core.media.data.dto.MediaDto
import com.quizzgame.shared.catalog.data.dto.BadgeDto
import com.quizzgame.shared.catalog.data.dto.UserQuizStateDto
import com.quizzgame.shared.catalog.data.dto.commerce.CommerceSummaryDto
import com.quizzgame.shared.catalog.data.dto.commerce.CommerceSummarySerializer
import com.quizzgame.shared.catalog.data.dto.commerce.GameModeDto
import com.quizzgame.shared.catalog.data.dto.commerce.GameModesSerializer
import kotlinx.serialization.Serializable

@Serializable
data class QuizEntryDto(
    val entryId: String,
    val title: String,
    val cover: MediaDto,
    val user: UserQuizStateDto,
    val availability: AvailabilityDto,
    val subtitle: String? = null,
    val description: String? = null,
    val accentColor: ColorDto? = null,
    val badge: BadgeDto? = null,
    val stats: QuizStatsDto? = null,
    val primaryAction: PrimaryActionDto? = null,
    @Serializable(with = CommerceSummarySerializer::class)
    val commerce: CommerceSummaryDto? = null,
    @Serializable(with = GameModesSerializer::class)
    val modes: List<GameModeDto>? = null,
)
