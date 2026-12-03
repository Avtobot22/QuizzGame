package com.quizzgame.shared.catalog.data.dto.commerce

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.json.JsonDecoder

internal object CommerceSummarySerializer : OptionalProjectionSerializer<CommerceSummaryDto>(
    CommerceSummaryDto.serializer().nullable,
)

internal object GameModesSerializer : OptionalProjectionSerializer<List<GameModeDto>>(
    ListSerializer(GameModeDto.serializer()).nullable,
)

/** Ошибка формата необязательного поля не мешает прочитать остальную карточку или детали игры. */
internal abstract class OptionalProjectionSerializer<T : Any>(
    private val serializer: KSerializer<T?>,
) : KSerializer<T?> by serializer {
    override fun deserialize(decoder: Decoder): T? {
        if (decoder !is JsonDecoder) return serializer.deserialize(decoder)
        val element = decoder.decodeJsonElement()
        return try {
            decoder.json.decodeFromJsonElement(serializer, element)
        } catch (_: SerializationException) {
            null
        }
    }
}
