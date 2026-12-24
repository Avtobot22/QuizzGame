package com.quizzgame.shared.room.data.session

import com.quizzgame.core.session.lifecycle.SessionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** App foreground lease. Коллекционеры Lobby освобождают только собственную подписку. */
internal class RoomForegroundLease(
    private val scope: CoroutineScope,
    private val lock: Mutex,
    private val account: StateFlow<SessionState>,
    private val onAcquire: suspend () -> Unit,
    private val onRelease: () -> Unit,
    private val onReconnect: suspend (Boolean) -> Unit,
) {
    private var owners = 0
    private var grace: Job? = null
    val active get() = owners > 0
    val held get() = active || grace?.isActive == true

    suspend fun run() {
        account.first { it is SessionState.Ready }
        lock.withLock {
            owners++
            grace?.cancel()
        }
        try {
            lock.withLock { onAcquire() }
            awaitCancellation()
        } finally {
            withContext(NonCancellable) {
                lock.withLock {
                    owners--
                    if (!active) scheduleStop()
                }
            }
        }
    }

    suspend fun reconnect() = lock.withLock { onReconnect(active) }

    private fun scheduleStop() {
        grace = scope.launch {
            delay(FOREGROUND_GRACE_MS)
            lock.withLock { if (!active) onRelease() }
        }
    }
}

private const val FOREGROUND_GRACE_MS = 1_500L
