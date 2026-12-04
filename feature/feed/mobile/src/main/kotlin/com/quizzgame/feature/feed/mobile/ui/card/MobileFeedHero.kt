package com.quizzgame.feature.feed.mobile.ui.card

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.quizzgame.shared.catalog.domain.entity.QuizCard

@Composable
internal fun MobileFeedHero(card: QuizCard, onClick: () -> Unit, modifier: Modifier = Modifier) {
    MobileQuizCover(card, onClick, modifier, featured = true)
}
