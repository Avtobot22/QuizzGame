package com.quizzgame.mobile.navigation

import androidx.compose.runtime.State
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.quizzgame.app.navigation.AuthReturnTarget
import com.quizzgame.app.navigation.AuthReturnTarget.CommerceStage
import com.quizzgame.core.navigation.chrome.NavigationChromePolicy
import com.quizzgame.core.navigation.chrome.navigationChrome
import com.quizzgame.feature.commerce.offer.mobile.navigation.MobileOfferRoute
import com.quizzgame.feature.commerce.offer.mobile.ui.MobileOfferScreen
import com.quizzgame.feature.commerce.paymentstatus.mobile.navigation.MobilePaymentStatusRoute
import com.quizzgame.feature.commerce.paymentstatus.mobile.ui.MobilePaymentStatusScreen
import com.quizzgame.feature.gamemode.mobile.navigation.MobileGameModeSelectionRoute
import com.quizzgame.feature.gamemode.mobile.ui.MobileGameModeSelectionScreen
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.commerce.domain.entity.CommerceTarget

internal fun EntryProviderScope<NavKey>.mobileCommerceEntries(
    current: State<MobileNavigationContext>,
) {
    val hidden = navigationChrome(NavigationChromePolicy.HIDDEN)
    entry<MobileGameModeSelectionRoute>(metadata = hidden) { route ->
        MobileGameModeSelectionScreen(
            route,
            current.value.onBack,
            onOffer = { mode, title, modes ->
                current.value.onNavigate(MobileOfferRoute(route.entryId, mode.value, title, modes))
            },

        )
    }
    entry<MobileOfferRoute>(metadata = hidden) { route ->
        val mode = GameModeId.parse(route.modeId)
        if (mode != null) {
            MobileOfferScreen(
                CommerceTarget(route.entryId, mode),
                current.value.onBack,
                authenticated = current.value.authenticated,
                onSignIn = {
                    current.value.onAuthFor(
                        AuthReturnTarget.Commerce(
                            route.entryId,
                            route.modeId,
                            CommerceStage.OFFER,
                            route.quizTitle,
                            route.modeTitles,
                        ),
                    )
                },
                quizTitle = route.quizTitle,
                modeTitles = route.modeTitles,
                onOrder = { current.value.onNavigate(MobilePaymentStatusRoute(it)) },
            )
        }
    }
    entry<MobilePaymentStatusRoute>(metadata = hidden) { route ->
        MobilePaymentStatusScreen(
            route.orderId,
            current.value.onBack,
            onCompleted = {
                current.value.onBack()
                current.value.onBack()
            },
        )
    }
}
