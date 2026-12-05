package com.quizzgame.feature.commerce.offer.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzButton
import com.quizzgame.core.designsystem.mobile.QuizzButtonStyle
import com.quizzgame.core.ui.media.quizzAccessDateTime
import com.quizzgame.core.ui.tokens.withTabularNumbers
import com.quizzgame.feature.commerce.offer.mobile.R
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
    Surface(modifier.fillMaxWidth(), color = colors.surfaceContainerLow, shape = MaterialTheme.shapes.large) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OfferHeading(title, offer.store.price.formatted, buy)
            OfferTerms(offer, modeTitles)
            QuizzButton(
                onSelect,
                Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                style = QuizzButtonStyle.TONAL,
                enabled = enabled,
            ) {
                val label = stringResource(R.string.commerce_priced_action, action, offer.store.price.formatted)
                if (working) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(loading)
                } else {
                    Text(action, Modifier.clearAndSetSemantics { text = AnnotatedString(label) })
                }
            }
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
