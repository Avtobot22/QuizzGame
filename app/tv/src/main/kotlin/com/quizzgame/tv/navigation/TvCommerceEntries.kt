package com.quizzgame.tv.navigation

import androidx.compose.runtime.State
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.quizzgame.app.navigation.AuthReturnTarget
import com.quizzgame.app.navigation.AuthReturnTarget.CommerceStage
import com.quizzgame.core.navigation.chrome.NavigationChromePolicy
import com.quizzgame.core.navigation.chrome.navigationChrome
import com.quizzgame.feature.commerce.offer.tv.navigation.TvOfferRoute
import com.quizzgame.feature.commerce.offer.tv.ui.TvOfferScreen
import com.quizzgame.feature.commerce.paymentstatus.tv.navigation.TvPaymentStatusRoute
import com.quizzgame.feature.commerce.paymentstatus.tv.ui.TvPaymentStatusScreen
import com.quizzgame.feature.dashboard.tv.domain.entity.DashboardTabId
import com.quizzgame.feature.dashboard.tv.navigation.DashboardContext
import com.quizzgame.feature.gamemode.tv.navigation.TvGameModeSelectionRoute
import com.quizzgame.feature.gamemode.tv.ui.TvGameModeSelectionScreen
import com.quizzgame.feature.room.tv.navigation.TvLobbyRoute
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.commerce.domain.entity.CommerceTarget

internal fun EntryProviderScope<NavKey>.tvCommerceEntries(
    current: State<DashboardContext>,
    root: State<TvNavigationContext>,
) {
    val hidden = navigationChrome(NavigationChromePolicy.HIDDEN)
    entry<TvGameModeSelectionRoute>(metadata = hidden) { route ->
        TvGameModeSelectionScreen(
            route,
            current.value.back,
            onOffer = { mode, title, modes ->
                current.value.open(TvOfferRoute(route.entryId, mode.value, title, modes))
            },
            onSignIn = { mode ->
                root.value.onAuthFor(
                    AuthReturnTarget.Commerce(
                        route.entryId,
                        mode.value,
                        CommerceStage.MODE,
                        fromLibrary = current.value.activeTab == DashboardTabId.LIBRARY,
                    ),
                )
            },
            onLobby = { current.value.open(TvLobbyRoute(it)) },
        )
    }
    entry<TvOfferRoute>(metadata = hidden) { route ->
        val mode = GameModeId.parse(route.modeId)
        if (mode != null) {
            TvOfferScreen(
                CommerceTarget(route.entryId, mode),
                current.value.back,
                authenticated = root.value.authenticated,
                onSignIn = {
                    root.value.onAuthFor(
                        AuthReturnTarget.Commerce(
                            route.entryId,
                            route.modeId,
                            CommerceStage.OFFER,
                            route.quizTitle,
                            route.modeTitles,
                            fromLibrary = current.value.activeTab == DashboardTabId.LIBRARY,
                        ),
                    )
                },
                quizTitle = route.quizTitle,
                modeTitles = route.modeTitles,
                onOrder = { current.value.open(TvPaymentStatusRoute(it)) },
            )
        }
    }
    entry<TvPaymentStatusRoute>(metadata = hidden) { route ->
        TvPaymentStatusScreen(
            route.orderId,
            current.value.back,
            onCompleted = {
                current.value.back()
                current.value.back()
            },
        )
    }
}
