package com.quizzgame.mobile.network.mocks

import android.content.Context
import com.quizzgame.debug.network.mocks.catalogEntries
import com.quizzgame.debug.network.mocks.localizedTabs
import com.quizzgame.mobile.R
import dev.androidmock.core.dsl.BodyAssetResolver
import dev.androidmock.core.dsl.RulesDsl
import dev.androidmock.core.request.HeaderEntry
import dev.androidmock.core.response.ResponseBody
import dev.androidmock.core.response.ResponseSpec
import kotlinx.serialization.json.Json

internal fun RulesDsl.mobileCatalogMockRules(assets: BodyAssetResolver, json: Json) {
    rule("catalog-dashboard", "/api/mobile/dashboard") {
        match { method("GET") }
        respondWith { _, _ ->
            MobileCatalogMockScenario.dashboardFailure() ?: catalogAsset(assets, "mobile-dashboard.json")
        }
    }
    rule("catalog-feed", "/api/mobile/feed") {
        match { method("GET") }
        respondWith { request, _ ->
            val query = request.url.query.associate { it.name to it.value }
            when {
                query["limit"] != "5" || query["railLimit"] != "6" -> ResponseSpec(status = 400)
                !query.containsKey("cursor") -> {
                    MobileCatalogMockScenario.recordFeedLoad()
                    catalogAsset(assets, "mobile-feed-page-1.json")
                }
                query["cursor"] == "opaque-mobile-feed-2" -> MobileCatalogMockScenario.appendFailure()
                    ?: catalogAsset(assets, "mobile-feed-page-2.json")
                else -> ResponseSpec(status = 400)
            }
        }
    }
    rule("catalog-rail", "/api/mobile/feed/sections/ebc9675e-2cd9-4ed7-a4b4-1d279d2ed004/items") {
        match { method("GET") }
        respondWith { request, _ ->
            val query = request.url.query.associate { it.name to it.value }
            if (query["cursor"] == "opaque-mobile-rail-2" && query["limit"] == "12") {
                MobileCatalogMockScenario.appendFailure() ?: catalogAsset(assets, "mobile-feed-rail-page-2.json")
            } else {
                ResponseSpec(status = 400)
            }
        }
    }
    quizEntryMockRules(assets, json)
}

private fun RulesDsl.quizEntryMockRules(assets: BodyAssetResolver, json: Json) {
    val entries = assets.catalogEntries(
        json,
        "mobile-quiz-entry.json",
        "mobile-feed-page-1.json",
        "mobile-feed-page-2.json",
        "mobile-feed-rail-page-2.json",
    )
    entries.forEach { (id, body) ->
        rule("catalog-entry-$id", "/api/mobile/quiz-entries/$id") {
            match { method("GET") }
            respond { bodyJson(body) }
        }
    }
}

private fun catalogAsset(assets: BodyAssetResolver, name: String) = catalogResponse(assets.read("mock/bodies/$name"))
private fun catalogResponse(bytes: ByteArray) = ResponseSpec(
    status = 200,
    headers = listOf(HeaderEntry("Content-Type", "application/json")),
    body = ResponseBody.Bytes(bytes),
)

internal fun localizedMobileCatalogAssets(
    context: Context,
    assets: BodyAssetResolver,
    json: Json,
): BodyAssetResolver = assets.localizedTabs(context, json, "mock/bodies/mobile-dashboard.json", mobileTabLabels)

private val mobileTabLabels = mapOf(
    "play" to R.string.navigation_play,
    "explore" to R.string.navigation_explore,
    "library" to R.string.navigation_library,
    "profile" to R.string.navigation_profile,
)
