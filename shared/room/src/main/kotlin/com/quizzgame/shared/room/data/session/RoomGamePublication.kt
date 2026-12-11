package com.quizzgame.shared.room.data.session

import com.quizzgame.shared.room.domain.entity.result.RoomResult
import com.quizzgame.shared.room.domain.repository.RoomGameRoom
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Вызывается под блокировкой membership. Один epoch на авторитетное подключение. */
internal class RoomGamePublication {
    private val current = MutableStateFlow<RoomResult<RoomGameRoom?>?>(null)
    val state = current.asStateFlow()
    var epoch: Long = 0
        private set

    fun invalidate() {
        epoch++
    }

    fun publish(room: ActiveRoom?) {
        val projection = room?.let { RoomGameRoom(it.saved.session, it.state.value, epoch, it.frame, it.connected) }
        current.value = RoomResult.Success(projection)
    }

    fun fail(result: RoomResult.Failed) {
        current.value = result
    }
}
