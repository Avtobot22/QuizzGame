package com.quizzgame.shared.game.data.mapper

import com.quizzgame.shared.game.data.dto.GameAnswerDto
import com.quizzgame.shared.game.data.dto.GameResultDto
import com.quizzgame.shared.game.data.dto.GameRevealDto
import com.quizzgame.shared.game.data.dto.GameSelfDto
import com.quizzgame.shared.game.data.dto.GameStandingDto
import com.quizzgame.shared.game.domain.entity.AnswerOutcome
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.domain.entity.GameResult
import com.quizzgame.shared.game.domain.entity.GameReveal
import com.quizzgame.shared.game.domain.entity.GameSelf
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import com.quizzgame.shared.game.domain.entity.GameStanding
import com.quizzgame.shared.game.domain.entity.GameStatistics
import com.quizzgame.shared.game.domain.entity.GameVoter
import com.quizzgame.shared.game.domain.entity.OwnAnswer
import com.quizzgame.shared.game.domain.entity.QuestionContent

internal fun GameSelfDto.toDomain(question: QuestionContent?, phase: GamePhase): GameSelf {
    require(score >= 0)
    require(answer == null || question != null)
    require(answerResult == null || phase == GamePhase.REVEAL && answer?.status in setOf("accepted", "missed"))
    val outcome = answerResult?.let {
        require(it.pointsAwarded in 0..score && it.totalScore == score && it.streak in 0..MAX_QUESTIONS)
        AnswerOutcome(it.correct, it.pointsAwarded, it.totalScore, it.streak)
    }
    return GameSelf(gameUuid(playerId), score, answer?.toDomain(requireNotNull(question), phase), outcome)
}

private fun GameAnswerDto.toDomain(question: QuestionContent, phase: GamePhase): OwnAnswer = when (status) {
    "accepted" -> {
        require(phase in ACCEPTED_PHASES)
        val options = requireNotNull(selection)
        require(question.validSelection(options))
        OwnAnswer.Accepted(gameUuid(requireNotNull(commandId)), options, gameInstant(requireNotNull(acceptedAt)))
    }
    "notSubmitted", "missed" -> {
        require(commandId == null && selection == null && acceptedAt == null)
        if (status == "missed") {
            require(phase == GamePhase.QUESTION_CLOSED || phase == GamePhase.REVEAL)
            OwnAnswer.Missed
        } else {
            OwnAnswer.NotSubmitted
        }
    }
    else -> invalidGame()
}

internal fun List<GameStandingDto>.toStandings(): List<GameStanding> {
    require(size <= MAX_PLAYERS)
    return map {
        require(it.rank in 1..size && it.score >= 0)
        require(it.pointsAwarded == null || it.pointsAwarded in 0..it.score)
        GameStanding(
            gameUuid(it.playerId),
            it.displayName.bounded(MAX_PLAYER_NAME),
            it.rank,
            it.score,
            it.pointsAwarded,
        )
    }.also { require(it.distinctBy(GameStanding::playerId).size == size) }
}

internal fun GameResultDto.toDomain(phase: GamePhase): GameResult {
    require(questionCount in 0..MAX_QUESTIONS && partial == (phase == GamePhase.ABORTED))
    return GameResult(
        gameInstant(finishedAt),
        reason.bounded(MAX_RESULT_REASON),
        standings.toStandings(),
        questionCount,
        partial,
        self?.let {
            require(it.answeredCount in 0..questionCount && it.correctCount in 0..it.answeredCount)
            require(it.bestStreak == null || it.bestStreak in 0..it.correctCount)
            GameStatistics(it.correctCount, it.answeredCount, it.bestStreak)
        },
    )
}

internal fun GameRevealDto.toDomain(question: QuestionContent): GameReveal {
    require(question.validSelection(correctOptionIds))
    val ids = question.options.map { it.id }.toSet()
    require(unansweredCount in 0..MAX_PLAYERS && distribution.size <= ids.size)
    val counts = distribution.associate {
        require(it.optionId in ids && it.count in 0..MAX_PLAYERS)
        it.optionId to it.count
    }
    require(counts.size == distribution.size)
    return GameReveal(
        correctOptionIds.toSet(),
        explanation?.bounded(MAX_EXPLANATION),
        counts,
        unansweredCount,
        publicVotes(question),
    )
}

private fun GameRevealDto.publicVotes(question: QuestionContent): Map<String, List<GameVoter>> {
    if (distribution.none { it.voters != null }) return emptyMap()
    val votes = distribution.associate { entry ->
        val voters = entry.voters.orEmpty()
        require(voters.size == entry.count)
        val players = voters.map { GameVoter(gameUuid(it.playerId), it.displayName.bounded(MAX_PLAYER_NAME)) }
        require(players.distinctBy(GameVoter::playerId).size == players.size)
        entry.optionId to players
    }
    val byPlayer = votes.values.flatten().groupBy(GameVoter::playerId)
    require(byPlayer.size + unansweredCount <= MAX_PLAYERS)
    byPlayer.values.forEach { choices ->
        require(choices.distinctBy(GameVoter::name).size == 1)
        val selections = votes.filterValues { choices.first() in it }.keys
        require(question.validSelection(selections.toList()))
    }
    return votes
}

internal fun GameSnapshot.validatePlayerResult() {
    val player = self ?: return
    val standing = (leaderboard ?: result?.standings)?.find { it.playerId == player.playerId }
    require(standing == null || standing.score == player.score)
    val accepted = player.answer as? OwnAnswer.Accepted
    if (accepted != null) {
        require(timing.openedAt == null || accepted.acceptedAt >= timing.openedAt)
        require(timing.deadlineAt == null || accepted.acceptedAt < timing.deadlineAt)
    }
    val published = reveal ?: return
    val selected = accepted?.selection.orEmpty().toSet()
    player.outcome?.let { require(it.correct == (published.correctOptionIds == selected)) }
    if (player.answer != null && published.voters.isNotEmpty()) {
        val votes = published.voters.filterValues { voters -> voters.any { it.playerId == player.playerId } }
        require(votes.keys == selected)
    }
}

private val ACCEPTED_PHASES = setOf(GamePhase.QUESTION_OPEN, GamePhase.QUESTION_CLOSED, GamePhase.REVEAL)

private const val MAX_PLAYER_NAME = 60
private const val MAX_RESULT_REASON = 40
private const val MAX_EXPLANATION = 360
