package com.quizzgame.core.error.ui.tv.testutil

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import com.quizzgame.core.error.ui.tv.tags.TvErrorTags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode
import org.junit.Assert.assertEquals

internal class TvErrorScreen(private val provider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<TvErrorScreen>(provider) {
    val error = KNode(provider) { hasTestTag(TvErrorTags.ROOT) }
    val host = KNode(provider) { hasText("Saved host content") }

    fun text(value: String): KNode = KNode(provider) { hasText(value) }

    fun action(label: String): KNode = KNode(provider) {
        hasText(label)
        hasClickAction()
    }

    fun textBounds(value: String) = provider.onNode(hasText(value), useUnmergedTree = true)
        .fetchSemanticsNode().boundsInRoot

    fun focusAction(label: String) {
        provider.onNode(hasText(label) and hasClickAction()).performSemanticsAction(SemanticsActions.RequestFocus)
    }

    fun assertPanelHorizontallyCentered() {
        val parent = provider.onNodeWithTag(TvErrorTags.ROOT).fetchSemanticsNode().boundsInRoot
        val body = provider.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite),
            useUnmergedTree = true,
        ).fetchSemanticsNode().boundsInRoot
        assertEquals("Status panel must be centered within its owner", parent.center.x, body.center.x, 1f)
    }
}
