package com.quizzgame.feature.game.mobile

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import com.quizzgame.feature.game.mobile.ui.tags.MobileGameTags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

internal class MobileGameTestScreen(private val provider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<MobileGameTestScreen>(provider) {
    fun text(value: String) = KNode(provider) { hasText(value) }

    fun answer(id: String) = KNode(provider) { hasTestTag(MobileGameTags.ANSWER + id) }
    fun votes(id: String) = KNode(provider) { hasTestTag(MobileGameTags.VOTES + id) }
    fun standing(id: String) = KNode(provider) { hasTestTag(MobileGameTags.STANDING + id) }
    val rank = KNode(provider) { hasTestTag(MobileGameTags.OWN_RANK) }
    val currentScore = KNode(provider) { hasTestTag(MobileGameTags.CURRENT_SCORE) }
    val correctAnswers = KNode(provider) { hasTestTag(MobileGameTags.CORRECT_ANSWERS) }
}
