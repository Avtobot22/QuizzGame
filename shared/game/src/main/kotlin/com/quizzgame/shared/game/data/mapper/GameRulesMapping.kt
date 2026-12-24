package com.quizzgame.shared.game.data.mapper

import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.game.data.dto.GameRulesDto
import com.quizzgame.shared.game.domain.entity.GamePacing
import com.quizzgame.shared.game.domain.entity.GameRules
import com.quizzgame.shared.game.domain.entity.InputTopology
import com.quizzgame.shared.game.domain.entity.ScorePolicy

internal fun GameRulesDto.toDomain(mode: GameModeId): GameRules {
    val topology = inputTopology.toTopology()
    val speed = pacing.toPacing()
    val scoring = scorePolicy.toScoring()
    val supported = when (mode) {
        GameModeId.Friends -> topology == InputTopology.PHONES && speed == GamePacing.HOST_ADVANCE
        GameModeId.Turbo   -> speed == GamePacing.AUTOMATIC
        else               -> false
    }
    if (!supported) throw UnsupportedGameProtocol()
    require(maxSpeedBonus == null || maxSpeedBonus >= 0)
    return GameRules(topology, speed, scoring, maxSpeedBonus)
}

private fun String.toTopology(): InputTopology = when (this) {
    "phones" -> InputTopology.PHONES
    "tvRemote" -> InputTopology.TV_REMOTE
    else -> throw UnsupportedGameProtocol()
}

private fun String.toPacing(): GamePacing = when (this) {
    "hostAdvance" -> GamePacing.HOST_ADVANCE
    "automatic" -> GamePacing.AUTOMATIC
    else -> throw UnsupportedGameProtocol()
}

private fun String.toScoring(): ScorePolicy = when (this) {
    "accuracy" -> ScorePolicy.ACCURACY
    "accuracyAndSpeed" -> ScorePolicy.ACCURACY_AND_SPEED
    else -> throw UnsupportedGameProtocol()
}
