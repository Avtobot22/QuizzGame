package com.quizzgame.tv.di

import android.content.Context
import com.quizzgame.app.network.AppNetworkGraphFactory
import com.quizzgame.app.network.AppNetworkSettings
import com.quizzgame.app.session.SessionManagerFactory
import com.quizzgame.core.coroutines.DispatcherProvider
import com.quizzgame.core.session.refresh.RefreshRevocationPolicy
import com.quizzgame.debug.network.debugAppNetworkFactory
import com.quizzgame.debug.network.mocks.SplashMockScenario
import com.quizzgame.debug.network.mocks.localizedTabs
import com.quizzgame.debug.startup.openDebugSession
import com.quizzgame.tv.BuildConfig
import com.quizzgame.tv.R
import com.quizzgame.tv.network.mocks.tvMockRules
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object AppServicesModule {
    @Provides
    fun sessionManagerFactory(
        @ApplicationContext context: Context,
        dispatchers: DispatcherProvider,
    ): SessionManagerFactory =
        SessionManagerFactory { openDebugSession(context, BuildConfig.DEBUG_SESSION_SCENARIO, dispatchers.io) }

    @Provides
    fun networkFactory(
        @ApplicationContext context: Context,
        settings: AppNetworkSettings,
        revocationPolicy: RefreshRevocationPolicy,
    ): AppNetworkGraphFactory {
        SplashMockScenario.initialize(context)
        return debugAppNetworkFactory(
            context,
            settings,
            "mock/bodies/refresh.json",
            BuildConfig.DEBUG_FAIL_NETWORK_ONCE,
            revocationPolicy,
            externalLoopbackPort = BuildConfig.ROOM_MOCK_PORT,
            platformRules = { assets, json ->
                val labels = mapOf(
                    "feed" to R.string.debug_tab_home,
                    "library" to R.string.debug_tab_library,
                    "settings" to R.string.debug_tab_settings,
                )
                tvMockRules(assets.localizedTabs(context, json, "mock/bodies/dashboard.json", labels), json)
            },
        )
    }
}
