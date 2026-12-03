package com.quizzgame.shared.catalog.domain.entity

import com.quizzgame.core.media.MediaSpec

/** Метаданные игры для витрины и коллекции. Доступ определяется отдельно. */
data class GamePreview(
    val title: String? = null,
    val description: String? = null,
    val cover: MediaSpec = MediaSpec.Placeholder,
    val modeTitles: Map<String, String> = emptyMap(),
)
