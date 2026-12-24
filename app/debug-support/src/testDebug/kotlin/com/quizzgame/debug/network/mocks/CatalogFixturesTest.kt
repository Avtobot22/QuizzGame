package com.quizzgame.debug.network.mocks

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CatalogFixturesTest {
    @Test
    fun featuredAndPagedDetailsKeepTheirOwnArtworkTitleAndPlayerState() {
        val featured = """{"entryId":"a","title":"Кино","image":{"name":"film"},"user":{"bookmarked":true}}"""
        val paged = """{"entryId":"b","title":"Космос","image":{"name":"space"},"user":{"bookmarked":false}}"""
        val files = mapOf(
            "entry" to """{"title":"История","cover":{},"modes":[]}""",
            "feed" to """{"sections":[{"item":$featured}]}""",
            "rail" to """{"items":[$paged]}""",
        )
        val assets = DebugMockAssets { files.getValue(it.substringAfterLast('/')).byteInputStream() }
        val entries = assets.catalogEntries(Json, "entry", "feed", "rail")
        assertEquals(JsonPrimitive("Кино"), entries.getValue("a")["title"])
        val details = entries.getValue("b")
        assertEquals(JsonPrimitive("Космос"), details["title"])
        assertEquals(JsonPrimitive("space"), details.getValue("cover").jsonObject["name"])
        assertEquals(JsonPrimitive(false), details.getValue("user").jsonObject["bookmarked"])
        assertEquals(Json.parseToJsonElement("[]"), details["modes"])
        assertFalse("image" in details)
    }
}
