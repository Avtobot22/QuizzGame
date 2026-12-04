package com.quizzgame.feature.gamemode.mobile

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import com.quizzgame.feature.gamemode.mobile.ui.tags.GameModeSelectionTags
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

internal class GameModeSelectionScreen(private val provider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<GameModeSelectionScreen>(provider) {
    fun action(id: GameModeId) = KNode(provider) { hasTestTag(GameModeSelectionTags.action(id)) }
}
