package com.quizzgame.tv.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.res.stringResource
import com.quizzgame.app.navigation.AuthReturnTarget
import com.quizzgame.core.designsystem.tv.QuizzTvMessageScreen
import com.quizzgame.core.navigation.chrome.NavigationChromePolicy
import com.quizzgame.core.navigation.chrome.navigationChrome
import com.quizzgame.core.navigation.registration.FeatureEntries
import com.quizzgame.feature.commerce.offer.tv.navigation.TvOfferRoute
import com.quizzgame.feature.dashboard.tv.domain.entity.DashboardTabId
import com.quizzgame.feature.dashboard.tv.navigation.DashboardContext
import com.quizzgame.feature.dashboard.tv.navigation.DashboardTabRoute
import com.quizzgame.feature.dashboard.tv.ui.TvDashboardScreen
import com.quizzgame.feature.feed.tv.ui.TvFeedScreen
import com.quizzgame.feature.gamemode.tv.navigation.TvGameModeSelectionRoute
import com.quizzgame.feature.library.tv.ui.TvLibraryScreen
import com.quizzgame.feature.quizentry.tv.navigation.QuizEntryRoute
import com.quizzgame.feature.quizentry.tv.ui.TvQuizEntryScreen
import com.quizzgame.feature.room.tv.navigation.TvLobbyRoute
import com.quizzgame.feature.room.tv.ui.TvLobbyScreen
import com.quizzgame.tv.R

@Composable
internal fun TvCatalogDashboard(navigation: TvNavigationContext) {
    val latest = rememberUpdatedState(navigation)
    val graphs = remember {
        setOf(
            FeatureEntries { scope, current ->
                scope.entry<DashboardTabRoute> { route ->
                    RestoreDashboardNavigation(latest.value, current.value)
                    when (route.id) {
                        DashboardTabId.FEED -> {
                            TvFeedScreen(
                                { current.value.open(QuizEntryRoute(it)) },
                                current.value.requestFocus,
                                onSignIn = { latest.value.onSignIn() },
                            )
                        }
                        DashboardTabId.LIBRARY -> TvLibraryScreen(
                            { latest.value.onAuthFor(AuthReturnTarget.Library) },
                            { current.value.open(QuizEntryRoute(it)) },
                            requestFocus = current.value.requestFocus,
                            onCatalog = { current.value.openFeed() },
                        )
                        DashboardTabId.SETTINGS -> {
                            QuizzTvMessageScreen(
                                stringResource(R.string.catalog_section_title),
                                stringResource(R.string.catalog_section_placeholder),
                            )
                        }
                    }
                }
                scope.entry<QuizEntryRoute>(metadata = navigationChrome(NavigationChromePolicy.HIDDEN)) { route ->
                    TvQuizEntryScreen(
                        route.entryId,
                        current.value.back,
                        onSignIn = {
                            latest.value.onAuthFor(
                                AuthReturnTarget.QuizEntry(
                                    route.entryId,
                                    fromLibrary = current.value.activeTab == DashboardTabId.LIBRARY,
                                ),
                            )
                        },
                        onModes = { current.value.open(TvGameModeSelectionRoute(route.entryId)) },
                    )
                }
                scope.tvCommerceEntries(current, latest)
                scope.entry<TvLobbyRoute>(metadata = navigationChrome(NavigationChromePolicy.HIDDEN)) { route ->
                    TvLobbyScreen(route.roomId, current.value.back)
                }
            },
        )
    }
    TvDashboardScreen(navigation.onProfile, graphs, onSignIn = { latest.value.onSignIn() })
}

private fun DashboardContext.deliverReturn(target: AuthReturnTarget?): Boolean = when (target) {
    AuthReturnTarget.Library -> openLibrary()
    is AuthReturnTarget.QuizEntry -> openCatalogEntry(target.entryId, target.fromLibrary)
    is AuthReturnTarget.Commerce -> {
        if (!openCatalogEntry(target.entryId, target.fromLibrary)) {
            false
        } else {
            open(TvGameModeSelectionRoute(target.entryId, target.modeId))
            if (target.stage == AuthReturnTarget.CommerceStage.OFFER) {
                open(TvOfferRoute(target.entryId, target.modeId, target.quizTitle, target.modeTitles))
            }
            true
        }
    }
    else -> false
}

private fun DashboardContext.openCatalogEntry(entryId: String, fromLibrary: Boolean): Boolean {
    val route = QuizEntryRoute(entryId)
    return if (fromLibrary && openLibrary()) open(route) else openInFeed(route)
}

@Composable
private fun RestoreDashboardNavigation(navigation: TvNavigationContext, dashboard: DashboardContext) {
    val pending = navigation.authReturn
    LaunchedEffect(pending?.id) {
        if (pending != null && dashboard.deliverReturn(pending.target)) navigation.acknowledgeReturn(pending.id)
    }
    LaunchedEffect(navigation.openSettings) {
        if (navigation.openSettings) {
            dashboard.openSettings()
            navigation.settingsHandled()
        }
    }
}
