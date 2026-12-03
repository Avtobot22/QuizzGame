package com.quizzgame.tv

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag

/** Видимый во время enter-анимации экран ещё не обязан владеть фокусом. */
internal fun ComposeTestRule.awaitFocused(tag: String) {
    val targets = onAllNodesWithTag(tag)
    try {
        waitUntil(5_000) {
            targets.fetchSemanticsNodes().any { it.config.getOrElse(SemanticsProperties.Focused) { false } }
        }
    } catch (failure: ComposeTimeoutException) {
        val current = onAllNodes(isFocused(), useUnmergedTree = true).fetchSemanticsNodes().map { node ->
            node.config.getOrNull(SemanticsProperties.TestTag) ?: "untagged"
        }
        val count = targets.fetchSemanticsNodes().size
        throw AssertionError("Expected focus on $tag, current=$current, targets=$count", failure)
    }
}
