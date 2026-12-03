package com.quizzgame.shared.commerce.data.mapper

import com.quizzgame.shared.catalog.data.mapper.toCatalogMedia
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.GamePreview
import com.quizzgame.shared.commerce.data.dto.GamePreviewDto
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement

internal fun JsonElement?.toGamePreview(): GamePreview? = this?.let { element ->
    runCatching { previewJson.decodeFromJsonElement<GamePreviewDto>(element) }.getOrNull()?.let { data ->
        GamePreview(
            data.title?.trim()?.takeIf { it.isNotEmpty() },
            data.description?.trim()?.takeIf { it.isNotEmpty() },
            data.cover.toCatalogMedia(),
            data.modeTitles.filter { (id, title) -> GameModeId.parse(id) != null && title.isNotBlank() },
        )
    }
}

private val previewJson = Json { ignoreUnknownKeys = true }
