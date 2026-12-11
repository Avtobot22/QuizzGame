package com.quizzgame.shared.game.data.mapper

import com.quizzgame.shared.game.domain.entity.GameSnapshot
import java.time.Instant

internal class GameProjection(val snapshot: GameSnapshot, val serverTime: Instant)
