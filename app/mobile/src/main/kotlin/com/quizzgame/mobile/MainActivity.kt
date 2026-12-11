package com.quizzgame.mobile

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.quizzgame.app.navigation.ExternalNavigationRouter
import com.quizzgame.app.presentation.AppRootViewModel
import com.quizzgame.app.presentation.CommerceForegroundViewModel
import com.quizzgame.core.designsystem.mobile.QuizzMobileTheme
import com.quizzgame.core.designsystem.mobile.media.LocalMobileMediaLoader
import com.quizzgame.core.media.android.CatalogMediaLoader
import com.quizzgame.core.navigation.policy.NavigationPolicy
import com.quizzgame.core.navigation.registration.FeatureEntries
import com.quizzgame.feature.authprovider.mobile.navigation.YandexAppLink
import com.quizzgame.feature.authprovider.mobile.navigation.YandexLinkInbox
import com.quizzgame.mobile.navigation.MobileCatalogNavigationHost
import com.quizzgame.mobile.navigation.MobileNavigationContext
import com.quizzgame.shared.room.domain.repository.RoomGameTransport
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val rootViewModel: AppRootViewModel by viewModels()
    private val commerceViewModel: CommerceForegroundViewModel by viewModels()

    @Inject
    lateinit var externalNavigationRouter: ExternalNavigationRouter

    @Inject
    internal lateinit var navigationGraphs: Set<@JvmSuppressWildcards FeatureEntries<MobileNavigationContext>>

    @Inject
    lateinit var navigationPolicies: Set<@JvmSuppressWildcards NavigationPolicy>

    @Inject
    lateinit var yandexLinkInbox: YandexLinkInbox

    @Inject
    lateinit var mediaLoader: CatalogMediaLoader

    @Inject
    lateinit var roomGameTransport: RoomGameTransport

    override fun onResume() {
        super.onResume()
        commerceViewModel.onResumed()
    }

    override fun onPause() {
        commerceViewModel.onPaused()
        super.onPause()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) { roomGameTransport.whileForeground() }
        }
        if (savedInstanceState == null) acceptNavigationIntent(intent)
        setContent {
            CompositionLocalProvider(
                LocalMobileMediaLoader provides mediaLoader,
            ) {
                QuizzMobileTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        MobileAppRoot(
                            navigationGraphs,
                            viewModel = rootViewModel,
                            policies = navigationPolicies,
                            mainContent = { state, navigator, entries, onBack, onSignIn ->
                                MobileCatalogNavigationHost(state, navigator, entries, onBack, onSignIn)
                            },
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        acceptNavigationIntent(intent)
    }

    private fun acceptNavigationIntent(intent: Intent) {
        val uri = intent.dataString ?: return
        val attempt = YandexAppLink.attemptId(this, uri)
        if (intent.action == Intent.ACTION_VIEW && attempt != null) {
            yandexLinkInbox.accept(attempt)
            return
        }
        externalNavigationRouter.parse(uri)?.let(rootViewModel::requestNavigation)
    }
}
