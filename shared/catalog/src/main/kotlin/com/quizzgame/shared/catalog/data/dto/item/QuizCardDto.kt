package com.quizzgame.shared.catalog.data.dto.item

import com.quizzgame.core.media.data.dto.MediaDto
import com.quizzgame.shared.catalog.data.dto.BadgeDto
import com.quizzgame.shared.catalog.data.dto.UserQuizStateDto
import com.quizzgame.shared.catalog.data.dto.commerce.CommerceSummaryDto
import com.quizzgame.shared.catalog.data.dto.commerce.CommerceSummarySerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("quiz")
data class QuizCardDto(
    val id: String,
    val entryId: String,
    val title: String,
    val image: MediaDto,
    val user: UserQuizStateDto,
    val subtitle: String? = null,
    val style: QuizCardStyleDto? = null,
    val badge: BadgeDto? = null,
    @Serializable(with = CommerceSummarySerializer::class)
    val commerce: CommerceSummaryDto? = null,
) : FeedItemDto
