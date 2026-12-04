package com.quizzgame.feature.library.mobile

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import com.quizzgame.feature.library.mobile.ui.tags.MobileLibraryTags
import io.github.kakaocup.compose.node.element.KNode

internal class LibraryVisualScreen(private val compose: SemanticsNodeInteractionsProvider) {
    fun entry(id: String) = KNode(compose) { hasTestTag(MobileLibraryTags.entry(id)) }

    fun height(id: String): Float {
        val bounds = compose.onNodeWithTag(MobileLibraryTags.entry(id)).getUnclippedBoundsInRoot()
        return (bounds.bottom - bounds.top).value
    }

    fun loadingHeight(index: Int): Float {
        val bounds = compose.onNodeWithTag(MobileLibraryTags.loadingCard(index), useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        return (bounds.bottom - bounds.top).value
    }
}
