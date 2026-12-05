package com.quizzgame.feature.commerce.offer.tv.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.media.QuizzTvGameCard
import com.quizzgame.core.ui.media.quizzAccessDateTime
import com.quizzgame.core.ui.tokens.withTabularNumbers
import com.quizzgame.feature.commerce.offer.tv.R
import com.quizzgame.shared.catalog.domain.entity.OfferKind
import com.quizzgame.shared.commerce.domain.entity.CommerceOffer
import com.quizzgame.core.ui.R as UiR

@Composable
internal fun OfferCard(
    offer: CommerceOffer,
    working: Boolean,
    enabled: Boolean,
    modeTitles: Map<String, String>,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit,
) {
    val buy = offer.kind == OfferKind.BUY
    val colors = MaterialTheme.colorScheme
    val title = stringResource(if (buy) R.string.commerce_purchase_label else R.string.commerce_rental_label)
    val action = stringResource(if (buy) R.string.commerce_buy else R.string.commerce_rent)
    val loading = stringResource(R.string.commerce_opening)
    QuizzTvGameCard(
        onClick = onSelect,
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                role = Role.Button
                if (working) stateDescription = loading
            },
        enabled = enabled,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OfferHeading(title, offer.store.price.formatted, buy)
            OfferTerms(offer, modeTitles)
            Text(
                if (working) loading else action,
                color = colors.primary,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

@Composable
private fun OfferHeading(title: String, price: String, buy: Boolean) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.padding(end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val icon = if (buy) UiR.drawable.ic_quizz_infinity else UiR.drawable.ic_quizz_clock
            Icon(painterResource(icon), null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        }
        Text(price, style = MaterialTheme.typography.headlineMedium.withTabularNumbers())
    }
}

@Composable
private fun OfferTerms(offer: CommerceOffer, modeTitles: Map<String, String>) {
    val buy = offer.kind == OfferKind.BUY
    val activationDeadline = offer.rental?.activateBefore
    val scope = offer.coveredModes.map { modeName(it, modeTitles) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            stringResource(if (buy) R.string.commerce_permanent else R.string.commerce_rental),
            style = MaterialTheme.typography.bodyMedium,
        )
        if (activationDeadline != null) {
            Text(
                stringResource(R.string.commerce_activation_deadline, quizzAccessDateTime(activationDeadline)),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Text(
            stringResource(R.string.commerce_coverage, scope.joinToString()),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
