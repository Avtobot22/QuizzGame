package com.quizzgame.debug.network.mocks

import android.content.Context
import dev.androidmock.core.dsl.BodyAssetResolver
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** В debug берём обложку, название и состояние игрока из той же карточки, которую показывает каталог. */
fun BodyAssetResolver.catalogEntries(json: Json, template: String, vararg pages: String): Map<String, JsonObject> {
    fun readObject(name: String) = json.parseToJsonElement(read("mock/bodies/$name").decodeToString()).jsonObject
    val details = readObject(template)
    val cards = pages.flatMap { name ->
        val page = readObject(name)
        val sections = page["sections"]?.jsonArray?.map { it.jsonObject } ?: listOf(page)
        sections.flatMap { section ->
            section["items"]?.jsonArray?.toList() ?: listOfNotNull(section["item"])
        }
    }
    val sharedFields = setOf("entryId", "title", "subtitle", "user", "commerce", "badge")
    return cards.associate {
        val card = it.jsonObject
        val id = card.getValue("entryId")
        val fields = card.filterKeys { key -> key in sharedFields }
        id.jsonPrimitive.content to JsonObject(details + fields + ("cover" to card.getValue("image")))
    }
}

/** Локализует только заголовки вкладок тестового дашборда. */
fun BodyAssetResolver.localizedTabs(
    context: Context,
    json: Json,
    dashboardPath: String,
    labels: Map<String, Int>,
): BodyAssetResolver = BodyAssetResolver { path ->
    val content = read(path)
    if (path != dashboardPath) return@BodyAssetResolver content
    val dashboard = json.parseToJsonElement(content.decodeToString()).jsonObject
    val tabs = dashboard.getValue("tabs").jsonArray.map {
        val tab = it.jsonObject
        val label = labels[tab.getValue("id").jsonPrimitive.content]
        if (label == null) tab else JsonObject(tab + ("title" to JsonPrimitive(context.getString(label))))
    }
    JsonObject(dashboard + ("tabs" to JsonArray(tabs))).toString().encodeToByteArray()
}
