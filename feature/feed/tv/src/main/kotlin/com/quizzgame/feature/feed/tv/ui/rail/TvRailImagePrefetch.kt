package com.quizzgame.feature.feed.tv.ui.rail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.paging.compose.LazyPagingItems
import com.quizzgame.core.designsystem.tv.media.LocalTvMediaLoader
import com.quizzgame.core.flags.CatalogPrefetch
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.shared.catalog.domain.entity.QuizCard
import kotlinx.coroutines.flow.collectLatest

@Composable
internal fun TvRailImagePrefetch(cards: LazyPagingItems<QuizCard>, settings: CatalogPrefetch) {
    if (!settings.enabled) return
    val images = LocalTvMediaLoader.current ?: return
    LaunchedEffect(cards, images, settings) {
        snapshotFlow {
            cards.itemSnapshotList.items.take(settings.depth).mapNotNull { (it.image as? MediaSpec.Remote)?.url }
        }.collectLatest { images.prefetch(it, settings.maxConcurrent) }
    }
}
