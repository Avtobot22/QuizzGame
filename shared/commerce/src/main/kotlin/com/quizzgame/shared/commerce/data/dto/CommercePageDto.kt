package com.quizzgame.shared.commerce.data.dto

import com.quizzgame.shared.catalog.data.dto.pagination.CursorPageInfoDto
import kotlinx.serialization.Serializable

@Serializable
internal data class CommercePageDto<T>(val items: List<T>, val page: CursorPageInfoDto)
