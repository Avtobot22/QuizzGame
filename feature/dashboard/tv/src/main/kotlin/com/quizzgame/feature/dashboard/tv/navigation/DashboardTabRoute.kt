package com.quizzgame.feature.dashboard.tv.navigation

import androidx.navigation3.runtime.NavKey
import com.quizzgame.feature.dashboard.tv.domain.entity.DashboardTabId
import kotlinx.serialization.Serializable

@Serializable
data class DashboardTabRoute(val id: DashboardTabId) : NavKey

data class DashboardContext(
    val requestFocus: Boolean,
    val open: (NavKey) -> Boolean,
    val back: () -> Unit,
    val openInFeed: (NavKey) -> Boolean = { false },
    val openSettings: () -> Unit = {},
    val openLibrary: () -> Boolean = { false },
    val openFeed: () -> Boolean = { false },
    val replace: (NavKey) -> Boolean = { open(it) },
    val home: () -> Unit = back,
    val activeTab: DashboardTabId = DashboardTabId.FEED,
)
