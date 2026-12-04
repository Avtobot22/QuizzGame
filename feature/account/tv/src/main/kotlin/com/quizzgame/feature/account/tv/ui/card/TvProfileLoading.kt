package com.quizzgame.feature.account.tv.ui.card

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import com.quizzgame.core.designsystem.tv.QuizzTvSkeleton
import com.quizzgame.core.designsystem.tv.media.QuizzTvGameCardShape
import com.quizzgame.core.ui.QuizzProfileSkeleton
import com.quizzgame.core.ui.tokens.QuizzIdentityDimensions
import com.quizzgame.feature.account.tv.R

@Composable
internal fun TvProfileLoading() {
    QuizzTvSkeleton(stringResource(R.string.profile_loading), Modifier.fillMaxWidth()) {
        QuizzProfileSkeleton(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.shapes.large,
            QuizzIdentityDimensions.tvAvatar.dp,
            72.dp,
            QuizzTvGameCardShape,
        )
    }
}
