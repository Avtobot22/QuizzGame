package com.quizzgame.feature.commerce.offer.tv.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvPageHeader
import com.quizzgame.core.designsystem.tv.QuizzTvScreenScaffold
import com.quizzgame.core.designsystem.tv.QuizzTvSkeleton
import com.quizzgame.core.designsystem.tv.media.QuizzTvGameHeader
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.core.ui.quizzSkeleton
import com.quizzgame.core.ui.tokens.QuizzTvLayout
import com.quizzgame.feature.commerce.offer.tv.R
import com.quizzgame.feature.commerce.offer.tv.presentation.TvOfferState
import com.quizzgame.feature.commerce.offer.tv.ui.tags.TvOfferTags
import com.quizzgame.shared.catalog.domain.entity.GamePreview
import com.quizzgame.shared.catalog.domain.entity.OfferKind
import com.quizzgame.shared.commerce.domain.entity.CommerceOffer

@Composable
internal fun OfferContent(
    state: TvOfferState,
    mode: String,
    onBack: () -> Unit,
    onReload: () -> Unit,
    onSignIn: () -> Unit,
    quizTitle: String? = null,
    modeTitles: Map<String, String> = emptyMap(),
    onSelect: (CommerceOffer) -> Unit,
) {
    val ready = state as? TvOfferState.Ready
    val preview = ready?.gamePreview
    val game = preview?.copy(title = preview.title ?: quizTitle) ?: GamePreview(title = quizTitle)
    val title = stringResource(R.string.commerce_title_offers)
    val offerFocus = remember { FocusRequester() }
    val showOffers = !ready?.offers.isNullOrEmpty()
    TvEntryFocus(offerFocus, showOffers)
    QuizzTvScreenScaffold(topBar = {
        QuizzTvPageHeader(
            title,
            onBack,
            backModifier = Modifier.testTag(TvOfferTags.BACK),
        )
    }) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).testTag(TvOfferTags.CONTENT),
            contentAlignment = Alignment.Center,
        ) {
            when {
                state == TvOfferState.Loading -> OfferSkeleton()
                state is TvOfferState.Error -> OfferUnavailable(state.problem, onReload, onSignIn)
                ready != null && ready.offers.isEmpty() -> OfferUnavailable(ready.problem, onReload, onSignIn)
                ready != null -> {
                    OfferComparison(
                        game,
                        mode,
                        ready,
                        modeTitles,
                        offerFocus,
                        onSelect,
                        onSignIn,
                    )
                }
            }
        }
    }
}

@Composable
private fun OfferComparison(
    game: GamePreview,
    mode: String,
    state: TvOfferState.Ready,
    modeTitles: Map<String, String>,
    offerFocus: FocusRequester,
    onSelect: (CommerceOffer) -> Unit,
    onSignIn: () -> Unit,
) {
    val modifier = Modifier.widthIn(max = 1120.dp).fillMaxSize()
        .verticalScroll(rememberScrollState()).padding(horizontal = QuizzTvLayout.screenInset.dp, vertical = 16.dp)
    BoxWithConstraints(modifier) {
        if (maxWidth >= 720.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                GameOverview(game, mode, Modifier.weight(0.4f))
                Column(Modifier.weight(0.6f)) {
                    AccessOptions(state, modeTitles, offerFocus, onSelect, onSignIn)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                GameOverview(game, mode)
                AccessOptions(state, modeTitles, offerFocus, onSelect, onSignIn)
            }
        }
    }
}

@Composable
private fun GameOverview(game: GamePreview, mode: String, modifier: Modifier = Modifier) {
    QuizzTvGameHeader(
        game.cover,
        game.title ?: mode,
        modifier,
        description = game.description,
        coverRatio = 16f / 9f,
    ) {
        if (game.title != null) {
            Text(mode, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun AccessOptions(
    state: TvOfferState.Ready,
    modeTitles: Map<String, String>,
    offerFocus: FocusRequester,
    onSelect: (CommerceOffer) -> Unit,
    onSignIn: () -> Unit,
) {
    val offers = state.offers.sortedBy { it.kind != OfferKind.BUY }
    val titles = modeTitles + state.gamePreview?.modeTitles.orEmpty()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        state.problem?.let { OfferInlineProblem(it, onSignIn) }
        offers.forEachIndexed { index, offer ->
            androidx.compose.runtime.key(offer.id) {
                OfferCard(
                    offer,
                    working = state.workingOfferId == offer.id,
                    enabled = state.workingOfferId == null,
                    modeTitles = titles,
                    modifier = if (index == 0) Modifier.focusRequester(offerFocus) else Modifier,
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
    QuizzTvSkeleton(stringResource(R.string.commerce_loading)) {
        BoxWithConstraints(
            Modifier.fillMaxSize().padding(horizontal = QuizzTvLayout.screenInset.dp, vertical = 16.dp),
        ) {
            if (maxWidth >= 720.dp) {
                Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                    OverviewSkeleton(Modifier.weight(0.4f))
                    OptionsSkeleton(Modifier.weight(0.6f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OverviewSkeleton()
                    OptionsSkeleton()
                }
            }
        }
    }
}

@Composable
private fun OverviewSkeleton(modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).quizzSkeleton(MaterialTheme.shapes.large))
        Box(Modifier.fillMaxWidth(0.48f).height(28.dp).quizzSkeleton())
        Box(Modifier.fillMaxWidth(0.85f).height(16.dp).quizzSkeleton())
    }
}

@Composable
private fun OptionsSkeleton(modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(2) {
            Box(Modifier.fillMaxWidth().height(136.dp).quizzSkeleton(MaterialTheme.shapes.large))
        }
    }
}
