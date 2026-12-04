package com.quizzgame.feature.library.mobile.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.media.QuizzMobileContentCard
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.media.quizzAccessDateTime
import com.quizzgame.core.ui.media.quizzModeTitle
import com.quizzgame.core.ui.tokens.QuizzPalette
import com.quizzgame.feature.library.mobile.R
import com.quizzgame.feature.library.mobile.ui.tags.MobileLibraryTags
import com.quizzgame.shared.catalog.domain.entity.ModeAccess
import com.quizzgame.shared.catalog.domain.entity.ModeAccessStatus
import com.quizzgame.shared.library.presentation.LibraryGame
import com.quizzgame.core.ui.R as UiR

@Composable
internal fun LibraryEntry(game: LibraryGame, onEntry: (String) -> Unit) {
    QuizzMobileContentCard(
        game.artwork?.cover ?: MediaSpec.Placeholder,
        { onEntry(game.entryId) },
        Modifier.fillMaxWidth().testTag(MobileLibraryTags.entry(game.entryId)),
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
        val color = QuizzPalette.primary80
        QuizzIconLabel(icon, iconSize = 14.dp, tint = color) {
            Text(status, color = color, style = MaterialTheme.typography.labelMedium)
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
