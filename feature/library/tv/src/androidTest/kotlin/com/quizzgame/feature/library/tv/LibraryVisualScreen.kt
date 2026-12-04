package com.quizzgame.feature.library.tv

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import com.quizzgame.feature.library.tv.ui.tags.TvLibraryTags
import io.github.kakaocup.compose.node.element.KNode

internal class LibraryVisualScreen(private val compose: SemanticsNodeInteractionsProvider) {
    fun entry(id: String) = KNode(compose) { hasTestTag(TvLibraryTags.entry(id)) }

    fun height(id: String): Float = heightForTag(TvLibraryTags.entry(id))

    fun catalogTileHeight(): Float = heightForTag(TvLibraryTags.CATALOG_TILE)

    private fun heightForTag(tag: String): Float {
        val bounds = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot()
        return (bounds.bottom - bounds.top).value
    }
}
