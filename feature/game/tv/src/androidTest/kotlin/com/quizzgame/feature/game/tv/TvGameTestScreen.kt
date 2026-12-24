package com.quizzgame.feature.game.tv

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import com.quizzgame.feature.game.tv.ui.tags.TvGameTags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

internal class TvGameTestScreen(private val provider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<TvGameTestScreen>(provider) {
    fun votes(id: String) = KNode(provider) { hasTestTag(TvGameTags.VOTES + id) }
    fun standing(id: String) = KNode(provider) { hasTestTag(TvGameTags.STANDING + id) }
    val home = KNode(provider) { hasTestTag(TvGameTags.HOME) }
    val advance = KNode(provider) { hasTestTag(TvGameTags.ADVANCE) }
    val details = KNode(provider) { hasTestTag(TvGameTags.VOTE_DETAILS) }
    val currentScore = KNode(provider) { hasTestTag(TvGameTags.CURRENT_SCORE) }
    val correctAnswers = KNode(provider) { hasTestTag(TvGameTags.CORRECT_ANSWERS) }
}
