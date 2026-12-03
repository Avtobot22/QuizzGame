package com.quizzgame.shared.room.presentation

import androidx.annotation.StringRes
import com.quizzgame.shared.room.R
import com.quizzgame.shared.room.domain.entity.session.RoomStreamState
import com.quizzgame.shared.room.domain.entity.snapshot.RoomPhase

/** Состояния перехода, подтверждённые протоколом комнаты. Готовность участников отображается в лобби. */
enum class RoomTransitionStage(@StringRes val label: Int, val inProgress: Boolean = false) {
    PREPARING(R.string.room_starting, inProgress = true),
    STARTED(R.string.room_started),
    RECONNECTING(R.string.room_reconnecting, inProgress = true),
    UNAVAILABLE(R.string.room_open_failed),
}

/** После потери связи сохраняет последнее известное состояние и показывает восстановление подключения. */
fun RoomStreamState.transitionStage(): RoomTransitionStage? = when (this) {
    is RoomStreamState.Active -> when (snapshot.phase) {
        RoomPhase.STARTING -> RoomTransitionStage.PREPARING
        RoomPhase.IN_GAME  -> RoomTransitionStage.STARTED
        else               -> null
    }

    is RoomStreamState.Started -> if (connected) RoomTransitionStage.STARTED else RoomTransitionStage.RECONNECTING
    is RoomStreamState.Reconnecting -> RoomTransitionStage.RECONNECTING.takeUnless { last?.phase == RoomPhase.LOBBY }
    is RoomStreamState.Failed -> RoomTransitionStage.UNAVAILABLE
    else -> null
}
