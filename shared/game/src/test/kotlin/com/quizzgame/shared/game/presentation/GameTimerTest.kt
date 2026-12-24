package com.quizzgame.shared.game.presentation

import com.quizzgame.shared.game.data.session.GameFixture
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.domain.entity.HostCheckpoint
import com.quizzgame.shared.game.domain.entity.HostWait
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Duration

class GameTimerTest {

    private val open = GameFixture().projection.snapshot

    @Test
    fun `answer bar shows the remaining fraction in range`() {
        val duration = Duration.between(open.timing.openedAt, open.timing.deadlineAt).toMillis()

        assertEquals(1f, open.answerTimeFraction(duration * 2))
        assertEquals(0.5f, open.answerTimeFraction(duration / 2))
        assertEquals(0f, open.answerTimeFraction(0))
    }

    @Test
    fun `host wait uses the reconnect deadline without an answer bar`() {
        val reconnectDeadline = requireNotNull(open.timing.deadlineAt).plusSeconds(10)
        val waiting = open.copy(
            phase = GamePhase.WAITING_FOR_HOST,
            waitingForHost = HostWait(reconnectDeadline, HostCheckpoint.PREPARING),
        )

        assertEquals(reconnectDeadline, waiting.timerDeadline)
        assertNull(waiting.answerTimeFraction(5_000))
    }
}
