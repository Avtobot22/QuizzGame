package com.quizzgame.feature.quizentry.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileLayout
import com.quizzgame.core.designsystem.mobile.QuizzMobileSkeleton
import com.quizzgame.core.designsystem.mobile.QuizzSkeletonLine
import com.quizzgame.core.ui.quizzSkeleton
import com.quizzgame.core.ui.tokens.QuizzDimensions
import com.quizzgame.feature.quizentry.mobile.R
import com.quizzgame.feature.quizentry.mobile.ui.tags.MobileQuizEntryTags

@Composable
internal fun MobileQuizEntrySkeleton(modifier: Modifier = Modifier, showModeAction: Boolean = false) {
    val textInset = Modifier.padding(horizontal = QuizzMobileLayout.pageGutter)
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        QuizzMobileSkeleton(
            stringResource(R.string.entry_loading),
            Modifier.widthIn(max = QuizzMobileLayout.contentWidth).fillMaxWidth().testTag(MobileQuizEntryTags.LOADING),
        ) {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    Modifier.fillMaxWidth().aspectRatio(QuizzMobileLayout.COVER_ASPECT_RATIO)
                        .quizzSkeleton(RectangleShape),
                )
                Column(textInset, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuizzSkeletonLine(Modifier.fillMaxWidth(0.25f))
                    QuizzSkeletonLine(Modifier.fillMaxWidth(0.95f).height(28.dp))
                    QuizzSkeletonLine(Modifier.fillMaxWidth(0.7f).height(28.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        QuizzSkeletonLine(Modifier.weight(1f).height(18.dp))
                        QuizzSkeletonLine(Modifier.weight(1f).height(18.dp))
                    }
                }
                Column(textInset, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuizzSkeletonLine(Modifier.fillMaxWidth(0.65f))
                    QuizzSkeletonLine(Modifier.fillMaxWidth())
                    QuizzSkeletonLine(Modifier.fillMaxWidth(0.9f))
                }
                Column(textInset, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(if (showModeAction) 2 else 1) {
                        Box(
                            Modifier.fillMaxWidth().height(QuizzDimensions.mobileMinTouchDp.dp)
                                .quizzSkeleton(MaterialTheme.shapes.large),
                        )
                    }
                }
            }
        }
    }
}
