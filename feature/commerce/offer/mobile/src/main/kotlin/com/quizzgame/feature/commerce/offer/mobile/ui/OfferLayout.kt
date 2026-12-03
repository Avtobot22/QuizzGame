package com.quizzgame.feature.commerce.offer.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.designsystem.mobile.QuizzMobileSkeleton
import com.quizzgame.core.designsystem.mobile.QuizzScreenScaffold
import com.quizzgame.core.designsystem.mobile.QuizzTopBar
import com.quizzgame.core.designsystem.mobile.media.QuizzMobileGameHeader
import com.quizzgame.core.ui.quizzSkeleton
import com.quizzgame.core.ui.tokens.QuizzCatalogDimensions
import com.quizzgame.feature.commerce.offer.mobile.R
import com.quizzgame.feature.commerce.offer.mobile.presentation.MobileOfferState
import com.quizzgame.feature.commerce.offer.mobile.ui.tags.MobileOfferTags
import com.quizzgame.shared.catalog.domain.entity.GamePreview
import com.quizzgame.shared.catalog.domain.entity.OfferKind
import com.quizzgame.shared.commerce.domain.entity.CommerceOffer

@Composable
internal fun OfferContent(
    state: MobileOfferState,
    mode: String,
    onBack: () -> Unit,
    onReload: () -> Unit,
    onSignIn: () -> Unit,
    quizTitle: String? = null,
    modeTitles: Map<String, String> = emptyMap(),
    onSelect: (CommerceOffer) -> Unit,
) {
    val ready = state as? MobileOfferState.Ready
    val preview = ready?.gamePreview
    val game = preview?.copy(title = preview.title ?: quizTitle) ?: GamePreview(title = quizTitle)
    val title = stringResource(R.string.commerce_title_offers)
    QuizzScreenScaffold(topBar = {
        QuizzTopBar(title, onBack = onBack)
    }) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).testTag(MobileOfferTags.CONTENT),
            contentAlignment = Alignment.Center,
        ) {
            when {
                state == MobileOfferState.Loading -> OfferSkeleton()
                state is MobileOfferState.Error -> OfferUnavailable(state.problem, onReload, onSignIn)
                ready != null && ready.offers.isEmpty() -> OfferUnavailable(ready.problem, onReload, onSignIn)
                ready != null -> {
                    OfferComparison(game, mode, ready, modeTitles, onSelect, onSignIn)
                }
            }
        }
    }
}

@Composable
private fun OfferComparison(
    game: GamePreview,
    mode: String,
    state: MobileOfferState.Ready,
    modeTitles: Map<String, String>,
    onSelect: (CommerceOffer) -> Unit,
    onSignIn: () -> Unit,
) {
    val modifier = Modifier.widthIn(max = QuizzMobileLayout.contentWidth).fillMaxSize()
        .verticalScroll(rememberScrollState()).padding(horizontal = QuizzMobileLayout.pageGutter, vertical = 16.dp)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GameOverview(game, mode)
        AccessOptions(state, modeTitles, onSelect, onSignIn)
    }
}

@Composable
private fun GameOverview(game: GamePreview, mode: String, modifier: Modifier = Modifier) {
    QuizzMobileGameHeader(
        game.cover,
        game.title ?: mode,
        modifier,
        description = game.description,
        coverRatio = QuizzCatalogDimensions.compactHeroAspectRatio,
    ) {
        if (game.title != null) {
            Text(mode, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun AccessOptions(
    state: MobileOfferState.Ready,
    modeTitles: Map<String, String>,
    onSelect: (CommerceOffer) -> Unit,
    onSignIn: () -> Unit,
) {
    val offers = state.offers.sortedBy { it.kind != OfferKind.BUY }
    val titles = modeTitles + state.gamePreview?.modeTitles.orEmpty()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        state.problem?.let { OfferInlineProblem(it, onSignIn) }
        offers.forEach { offer ->
            androidx.compose.runtime.key(offer.id) {
                OfferCard(
                    offer,
                    working = state.workingOfferId == offer.id,
                    enabled = state.workingOfferId == null,
                    modeTitles = titles,
                ) { onSelect(offer) }
            }
        }
        Text(
            stringResource(R.string.commerce_google_play),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun OfferSkeleton() {
    QuizzMobileSkeleton(stringResource(R.string.commerce_loading)) {
        Column(
            Modifier.widthIn(max = QuizzMobileLayout.contentWidth).fillMaxSize()
                .padding(horizontal = QuizzMobileLayout.pageGutter, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OverviewSkeleton()
            OptionsSkeleton()
        }
    }
}

@Composable
private fun OverviewSkeleton(modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(QuizzCatalogDimensions.compactHeroAspectRatio)
                .quizzSkeleton(RectangleShape),
        )
        Box(Modifier.fillMaxWidth(0.48f).height(28.dp).quizzSkeleton())
        Box(Modifier.fillMaxWidth(0.85f).height(16.dp).quizzSkeleton())
    }
}

@Composable
private fun OptionsSkeleton(modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(2) {
            Box(Modifier.fillMaxWidth().height(148.dp).quizzSkeleton(MaterialTheme.shapes.large))
        }
    }
}
