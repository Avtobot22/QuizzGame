package com.quizzgame.shared.game.presentation

import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.presentation.ErrorSurface
import com.quizzgame.shared.game.data.session.GameFixture
import com.quizzgame.shared.game.domain.entity.GameConnectionState
import com.quizzgame.shared.game.domain.entity.GameState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GameConnectionErrorTest {

    @Test
    fun `connecting and live use regular content`() {
        assertNull(state(GameConnectionState.CONNECTING).connectionError())
        assertNull(state(GameConnectionState.LIVE).connectionError())
    }

    @Test
    fun `reconnect keeps the current question and offers retry`() {
        val spec = requireNotNull(state(GameConnectionState.RECONNECTING).connectionError())

        assertEquals(ErrorSurface.BANNER, spec.surface)
        assertEquals(listOf(ErrorActionKind.RETRY), spec.actions)
    }

    @Test
    fun `reconnect before receiving a question offers retry and back`() {
        val state = GameUiState(GameState(connection = GameConnectionState.RECONNECTING))
        val spec = requireNotNull(state.connectionError())

        assertEquals(ErrorSurface.BLOCKING, spec.surface)
        assertEquals(listOf(ErrorActionKind.RETRY, ErrorActionKind.GO_BACK), spec.actions)
    }

    @Test
    fun `incompatible version and closed session hide old content and only offer back`() {
        listOf(GameConnectionState.INCOMPATIBLE, GameConnectionState.MEMBERSHIP_ENDED).forEach {
            val spec = requireNotNull(state(it).connectionError())

            assertEquals(ErrorSurface.BLOCKING, spec.surface)
            assertEquals(listOf(ErrorActionKind.GO_BACK), spec.actions)
        }
    }

    private fun state(connection: GameConnectionState) = GameUiState(
        GameState(snapshot = GameFixture().projection.snapshot, connection = connection),
    )
}
