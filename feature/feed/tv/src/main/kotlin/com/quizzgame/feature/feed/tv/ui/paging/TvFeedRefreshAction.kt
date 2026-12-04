package com.quizzgame.feature.feed.tv.ui.paging

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.quizzgame.core.designsystem.tv.QuizzTvRefreshButton
import com.quizzgame.feature.feed.tv.R
import com.quizzgame.feature.feed.tv.ui.tags.TvFeedTags

@Composable
internal fun TvFeedRefreshAction(refreshing: Boolean, onRefresh: () -> Unit) {
    QuizzTvRefreshButton(
        stringResource(if (refreshing) R.string.feed_refreshing else R.string.feed_refresh),
        onRefresh,
        Modifier.testTag(TvFeedTags.REFRESH),
        refreshing = refreshing,
    )
}
