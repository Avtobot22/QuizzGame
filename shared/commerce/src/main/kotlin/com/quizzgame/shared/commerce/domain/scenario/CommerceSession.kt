package com.quizzgame.shared.commerce.domain.scenario

import com.quizzgame.core.session.lifecycle.SessionState
import com.quizzgame.core.session.lifecycle.SessionStateReader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class CommerceSession @Inject constructor(private val sessions: SessionStateReader) {
    suspend fun generation(): Long? = (sessions.current() as? SessionState.Authenticated)?.sessionGeneration
}

@Singleton
class CommerceInvalidation @Inject constructor() {
    private val updates = MutableStateFlow(0L)
    val revision = updates.asStateFlow()

    internal fun refresh() = updates.update { it + 1 }
}
