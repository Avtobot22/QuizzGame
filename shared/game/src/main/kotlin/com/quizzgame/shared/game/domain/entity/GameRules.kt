package com.quizzgame.shared.game.domain.entity

data class GameRules(
    val inputTopology: InputTopology,
    val pacing: GamePacing,
    val scoring: ScorePolicy,
    val maxSpeedBonus: Int?,
)

enum class InputTopology {
    PHONES,
    TV_REMOTE,
}

enum class GamePacing {
    HOST_ADVANCE,
    AUTOMATIC,
}

enum class ScorePolicy {
    ACCURACY,
    ACCURACY_AND_SPEED,
}
