package com.quizzgame.core.designsystem.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import com.quizzgame.core.designsystem.tv.media.QuizzTvGameCardShape
import com.quizzgame.core.designsystem.tv.media.quizzTvCoverHeight
import com.quizzgame.core.ui.QuizzSkeleton
import com.quizzgame.core.ui.quizzSkeleton
import com.quizzgame.core.ui.tokens.QuizzTvLayout

@Composable
fun QuizzTvSkeleton(label: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    QuizzSkeleton(
        label,
        lerp(colors.surface, colors.onSurface, 0.07f),
        lerp(colors.surface, colors.onSurface, 0.14f),
        modifier,
        content,
    )
}

@Composable
fun QuizzTvCatalogSkeleton(
    label: String,
    modifier: Modifier = Modifier,
    showNavigation: Boolean = false,
    showFeatured: Boolean = false,
) {
    QuizzTvSkeleton(label, modifier.fillMaxSize()) {
        Column {
            if (showNavigation) NavigationSkeleton()
            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(QuizzTvLayout.sectionGap.dp),
            ) {
                if (showFeatured) item(key = "skeleton-featured") { FeaturedSkeleton() }
                items(3, key = { "skeleton-section-$it" }) { QuizzTvSkeletonRail() }
            }
        }
    }
}

@Composable
private fun NavigationSkeleton() {
    Box(
        Modifier.padding(horizontal = QuizzTvLayout.screenInset.dp, vertical = QuizzTvLayout.verticalInset.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(QuizzTvLayout.buttonHeight.dp).quizzSkeleton(MaterialTheme.shapes.medium))
    }
}

@Composable
fun QuizzTvSkeletonRail(modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Column(
            Modifier.padding(
                horizontal = QuizzTvLayout.screenInset.dp,
            ).heightIn(min = QuizzTvLayout.railHeaderHeight.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(Modifier.width(200.dp).height(28.dp).quizzSkeleton())
            Box(Modifier.width(140.dp).height(20.dp).quizzSkeleton())
        }
        LazyRow(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = QuizzTvLayout.screenInset.dp,
                vertical = QuizzTvLayout.focusInset.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(QuizzTvLayout.itemGap.dp),
        ) {
            items(4, key = { "skeleton-card-$it" }) { QuizzTvSkeletonCard() }
        }
    }
}

@Composable
fun QuizzTvSkeletonCard(modifier: Modifier = Modifier) {
    Box(
        modifier.width(QuizzTvLayout.cardWidth.dp).height(quizzTvCoverHeight()).quizzSkeleton(QuizzTvGameCardShape),
    )
}

@Composable
private fun FeaturedSkeleton() {
    val contentInset = QuizzTvLayout.featuredContentInset.dp
    Box(
        Modifier.fillMaxWidth().padding(horizontal = QuizzTvLayout.screenInset.dp)
            .height(QuizzTvLayout.featuredHeight.dp)
            .background(MaterialTheme.colorScheme.surface, QuizzTvGameCardShape),
    ) {
        Column(
            Modifier.align(Alignment.CenterStart).padding(horizontal = contentInset),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.width(92.dp).height(16.dp).quizzSkeleton())
            Box(Modifier.width(200.dp).height(34.dp).quizzSkeleton())
            Box(Modifier.width(156.dp).height(20.dp).quizzSkeleton())
            Box(Modifier.width(124.dp).height(QuizzTvLayout.buttonHeight.dp).quizzSkeleton())
        }
        Box(
            Modifier.align(Alignment.TopEnd).padding(top = 12.dp, end = contentInset)
                .width(QuizzTvLayout.navigationActionWidth.dp).height(QuizzTvLayout.buttonHeight.dp)
                .quizzSkeleton(MaterialTheme.shapes.medium),
        )
    }
}
