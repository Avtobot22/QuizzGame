package com.quizzgame.feature.library.tv.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.media.QuizzTvContentCard
import com.quizzgame.core.designsystem.tv.media.QuizzTvGameCard
import com.quizzgame.core.designsystem.tv.media.quizzTvContentCardHeight
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.media.quizzAccessDateTime
import com.quizzgame.core.ui.media.quizzModeTitle
import com.quizzgame.core.ui.tokens.QuizzCatalogDimensions
import com.quizzgame.core.ui.tokens.QuizzPalette
import com.quizzgame.feature.library.tv.R
import com.quizzgame.feature.library.tv.ui.tags.TvLibraryTags
import com.quizzgame.shared.catalog.domain.entity.ModeAccess
import com.quizzgame.shared.catalog.domain.entity.ModeAccessStatus
import com.quizzgame.shared.library.presentation.LibraryGame
import com.quizzgame.core.ui.R as UiR

@Composable
internal fun LibraryEntry(game: LibraryGame, onEntry: (String) -> Unit) {
    QuizzTvContentCard(
        game.artwork?.cover ?: MediaSpec.Placeholder,
        { onEntry(game.entryId) },
        Modifier.fillMaxWidth().testTag(TvLibraryTags.entry(game.entryId)),
    ) {
        Text(
            game.title ?: stringResource(R.string.library_item_fallback),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        LibraryGameAccess(game)
    }
}

@Composable
internal fun LibraryCatalogTile(onCatalog: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    QuizzTvGameCard(
        onCatalog,
        Modifier.fillMaxWidth().testTag(TvLibraryTags.CATALOG_TILE),
        containerColor = lerp(colors.surface, colors.primaryContainer, 0.18f),
    ) {
        Box(
            Modifier.fillMaxWidth().heightIn(min = quizzTvContentCardHeight()).fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            Spacer(Modifier.fillMaxWidth().aspectRatio(QuizzCatalogDimensions.artworkAspectRatio))
            LibraryCatalogTileCopy()
        }
    }
}

@Composable
private fun LibraryCatalogTileCopy() {
    val colors = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            painterResource(UiR.drawable.ic_quizz_search),
            null,
            Modifier.size(30.dp),
            tint = colors.primary,
        )
        Text(
            stringResource(R.string.library_catalog),
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface,
        )
    }
}

@Composable
private fun LibraryGameAccess(game: LibraryGame) {
    game.accessGroups.forEach { (access, revoked, modeIds) ->
        val modes = modeIds.map { id ->
            quizzModeTitle(id.value, game.artwork?.modeTitles?.get(id.value))
        }
        val status = if (revoked) stringResource(R.string.library_revoked) else accessLabel(access)
        if (modes.isNotEmpty()) {
            Text(
                modes.joinToString(),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f),
            )
        }
        val icon = if (access.status == ModeAccessStatus.OWNED) {
            UiR.drawable.ic_quizz_infinity
        } else {
            UiR.drawable.ic_quizz_clock
        }
        QuizzIconLabel(icon, iconSize = 16.dp, tint = QuizzPalette.primary80) {
            Text(status, color = QuizzPalette.primary80, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun accessLabel(access: ModeAccess): String = when (access.status) {
    ModeAccessStatus.FREE -> stringResource(R.string.library_free)
    ModeAccessStatus.OWNED -> stringResource(R.string.library_owned)
    ModeAccessStatus.RENTAL_READY -> access.activateBefore?.let {
        stringResource(R.string.library_activate_before, quizzAccessDateTime(it))
    } ?: stringResource(R.string.library_rental_ready)
    ModeAccessStatus.RENTAL_ACTIVE -> access.expiresAt?.let {
        stringResource(R.string.library_rental_until, quizzAccessDateTime(it))
    } ?: stringResource(R.string.library_unavailable)
    ModeAccessStatus.RENTAL_EXPIRED -> stringResource(R.string.library_rental_expired)
    ModeAccessStatus.PURCHASE_REQUIRED -> stringResource(R.string.library_requires_access)
    ModeAccessStatus.UNAVAILABLE, ModeAccessStatus.UNKNOWN -> stringResource(R.string.library_unavailable)
}
