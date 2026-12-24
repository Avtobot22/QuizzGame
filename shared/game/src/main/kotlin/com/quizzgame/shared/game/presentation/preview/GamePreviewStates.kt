package com.quizzgame.shared.game.presentation.preview

import com.quizzgame.core.media.MediaSpec
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.game.domain.entity.AnswerInteraction
import com.quizzgame.shared.game.domain.entity.AnswerOutcome
import com.quizzgame.shared.game.domain.entity.AnswerSubmissionState
import com.quizzgame.shared.game.domain.entity.GameConnectionState
import com.quizzgame.shared.game.domain.entity.GameId
import com.quizzgame.shared.game.domain.entity.GamePacing
import com.quizzgame.shared.game.domain.entity.GamePermissions
import com.quizzgame.shared.game.domain.entity.GamePhase
import com.quizzgame.shared.game.domain.entity.GameResult
import com.quizzgame.shared.game.domain.entity.GameReveal
import com.quizzgame.shared.game.domain.entity.GameRules
import com.quizzgame.shared.game.domain.entity.GameSelf
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import com.quizzgame.shared.game.domain.entity.GameStanding
import com.quizzgame.shared.game.domain.entity.GameState
import com.quizzgame.shared.game.domain.entity.GameStatistics
import com.quizzgame.shared.game.domain.entity.GameTimeAnchor
import com.quizzgame.shared.game.domain.entity.GameTiming
import com.quizzgame.shared.game.domain.entity.GameVoter
import com.quizzgame.shared.game.domain.entity.HostCheckpoint
import com.quizzgame.shared.game.domain.entity.HostPresence
import com.quizzgame.shared.game.domain.entity.HostWait
import com.quizzgame.shared.game.domain.entity.InputTopology
import com.quizzgame.shared.game.domain.entity.OwnAnswer
import com.quizzgame.shared.game.domain.entity.QuestionContent
import com.quizzgame.shared.game.domain.entity.QuestionImage
import com.quizzgame.shared.game.domain.entity.QuestionLayout
import com.quizzgame.shared.game.domain.entity.QuestionOption
import com.quizzgame.shared.game.domain.entity.ScorePolicy
import com.quizzgame.shared.game.presentation.GameUiState
import com.quizzgame.shared.room.domain.entity.session.RoomId
import java.time.Instant
import java.util.UUID

// Синтетические данные используются только Compose Preview.
fun gamePreviewStates(tv: Boolean): Sequence<GameUiState> {
    val base = sampleGame(tv)
    val questions = QuestionLayout.entries.map { layout ->
        val sample = base.snapshot?.copy(phaseId = UUID(1, layout.ordinal.toLong()), question = sampleQuestion(layout))
        GameUiState(base.copy(snapshot = sample))
    }
    val snapshot = requireNotNull(base.snapshot)
    val final = sampleFinal(snapshot)
    val waiting = snapshot.copy(
        phase = GamePhase.WAITING_FOR_HOST,
        question = null,
        waitingForHost = HostWait(DEADLINE, HostCheckpoint.PREPARING),
    )
    val reveal = snapshot.copy(
        phase = GamePhase.REVEAL,
        self = snapshot.self?.copy(
            score = SAMPLE_SCORE + SAMPLE_POINTS,
            answer = OwnAnswer.Accepted(SAMPLE_PHASE, listOf("гималаи"), OPENED),
            outcome = AnswerOutcome(true, SAMPLE_POINTS, SAMPLE_SCORE + SAMPLE_POINTS, 1),
        ),
        permissions = snapshot.permissions.copy(canAnswer = false, canAdvance = tv),
        reveal = sampleReveal(),
    )
    val countdown = snapshot.copy(
        phase = GamePhase.COUNTDOWN,
        timing = snapshot.timing.copy(phaseEndsAt = COUNTDOWN_END),
    )
    val paused = if (tv) {
        listOf(
            waiting,
            waiting.copy(
                hostPresence = HostPresence(true, DEADLINE),
                permissions = waiting.permissions.copy(canResume = true),
            ),
        )
    } else {
        listOf(waiting)
    }
    val finalResult = requireNotNull(final.result)
    val soloStanding = final.copy(result = finalResult.copy(standings = finalResult.standings.take(1)))
    val finalStates = if (tv) {
        listOf(final, soloStanding) + soloTvPreviews(snapshot)
    } else {
        listOf(final, final.copy(result = finalResult.copy(self = null)))
    }
    val sessions = listOf(countdown, reveal) + paused + finalStates
    val errors = listOf(
        base.copy(connection = GameConnectionState.RECONNECTING, anchor = null),
        GameState(connection = GameConnectionState.INCOMPATIBLE),
        GameState(connection = GameConnectionState.MEMBERSHIP_ENDED),
    )
    val gameStates = sessions.map {
        val ready = tv && (it.permissions.canResume || it.permissions.canAdvance)
        GameUiState(base.copy(snapshot = it, presenceReady = ready))
    }
    val selections = if (tv) emptyList() else mobileAnswerPreviews(base, snapshot)
    val states = listOf(GameUiState()) + questions + gameStates + errors.map { GameUiState(it) } + selections
    return (states + boardPreviews(base, reveal)).asSequence()
}

private fun boardPreviews(base: GameState, reveal: GameSnapshot): List<GameUiState> {
    val board = reveal.copy(
        phase = GamePhase.LEADERBOARD,
        phaseId = BOARD_PHASE,
        question = null,
        reveal = null,
        self = reveal.self?.copy(answer = null, outcome = null),
        leaderboard = SAMPLE_STANDINGS.map { it.copy(pointsAwarded = if (it.rank <= 2) SAMPLE_POINTS else 0L) },
    )
    return listOf(board, board.copy(phase = GamePhase.ROUND_SUMMARY, phaseId = SUMMARY_PHASE)).map {
        GameUiState(base.copy(snapshot = it))
    }
}

private fun sampleReveal(): GameReveal {
    val voters = SAMPLE_STANDINGS.map { GameVoter(it.playerId, it.name) }
    val votes = mapOf(
        "уральские горы" to voters.takeLast(1),
        "кавказские горы" to emptyList(),
        "гималаи" to voters.take(2),
        "анды" to listOf(voters[2]),
    )
    return GameReveal(setOf("гималаи"), "Эверест находится в Гималаях.", votes.mapValues { it.value.size }, 0, votes)
}

private fun mobileAnswerPreviews(base: GameState, snapshot: GameSnapshot): List<GameUiState> {
    val comparison = sampleQuestion(QuestionLayout.COMPARISON)
    val comparisonState = base.copy(snapshot = snapshot.copy(question = comparison))
    val selection = listOf(comparison.options.first().id)
    val accepted = AnswerSubmissionState.Accepted(selection, SAMPLE_PHASE)
    return listOf(
        GameUiState(comparisonState, draft = selection),
        GameUiState(comparisonState.copy(submission = accepted)),
    )
}

private fun soloTvPreviews(snapshot: GameSnapshot): List<GameSnapshot> {
    val question = snapshot.copy(
        modeId = GameModeId.Turbo,
        rules = snapshot.rules.copy(inputTopology = InputTopology.TV_REMOTE, pacing = GamePacing.AUTOMATIC),
        self = GameSelf(SAMPLE_PLAYER, SAMPLE_SCORE, null, null),
        permissions = snapshot.permissions.copy(canAnswer = true),
    )
    return listOf(question, sampleFinal(question))
}

private fun sampleFinal(snapshot: GameSnapshot) = snapshot.copy(
    phase = GamePhase.FINISHED,
    question = null,
    timing = GameTiming(null, null, null, null),
    permissions = GamePermissions(false, false, false, false, false),
    self = snapshot.self?.copy(score = SAMPLE_SCORE + SAMPLE_POINTS),
    result = GameResult(
        OPENED,
        "completed",
        if (snapshot.rules.inputTopology == InputTopology.TV_REMOTE) SAMPLE_STANDINGS.take(1) else SAMPLE_STANDINGS,
        SAMPLE_TOTAL,
        false,
        snapshot.self?.let { GameStatistics(SAMPLE_CORRECT, SAMPLE_ANSWERED, SAMPLE_STREAK) },
    ),
)

private fun sampleGame(tv: Boolean) = GameState(
    snapshot = GameSnapshot(
        id = GameId(RoomId(UUID(0, 1)), UUID(0, 2)),
        version = 1,
        modeId = GameModeId.Friends,
        rules = GameRules(InputTopology.PHONES, GamePacing.HOST_ADVANCE, ScorePolicy.ACCURACY, null),
        phase = GamePhase.QUESTION_OPEN,
        phaseId = SAMPLE_PHASE,
        timing = GameTiming(OPENED, DEADLINE, null, null),
        question = sampleQuestion(QuestionLayout.TEXT_GRID),
        answerProgress = null,
        permissions = GamePermissions(!tv, false, tv, false, false),
        self = if (tv) null else GameSelf(SAMPLE_PLAYER, SAMPLE_SCORE, null, null),
        reveal = null,
        leaderboard = null,
        result = null,
        hostPresence = null,
        waitingForHost = null,
    ),
    connection = GameConnectionState.LIVE,
    anchor = GameTimeAnchor(OPENED.toEpochMilli(), Long.MAX_VALUE, 0),
    foreground = true,
    presenceReady = tv,
)

private fun sampleQuestion(layout: QuestionLayout): QuestionContent {
    val image = QuestionImage(MediaSpec.Remote("https://example.test/quiz.webp"), "Горный пейзаж")
    val (prompt, text) = when (layout) {
        QuestionLayout.COMPARISON -> "Какая вершина выше?" to listOf("Эльбрус", "Монблан")
        QuestionLayout.STATEMENT -> "Эверест находится в Гималаях?" to listOf("Да", "Нет")
        else -> {
            "На какой из горных систем находится самая высокая вершина мира?" to
                listOf("Уральские горы", "Кавказские горы", "Гималаи", "Анды")
        }
    }
    return QuestionContent(
        SAMPLE_INSTANCE, SAMPLE_QUESTION, SAMPLE_INDEX, SAMPLE_TOTAL, 1, "География", layout,
        if (layout == QuestionLayout.IMAGE_CHOICES) {
            AnswerInteraction.MultiChoice(
                1,
                2,
            )
        } else {
            AnswerInteraction.SingleChoice
        },
        prompt,
        image.takeIf { layout == QuestionLayout.IMAGE_HERO || layout == QuestionLayout.MEDIA_SPLIT },
        text.mapIndexed { index, label ->
            QuestionOption(
                label.lowercase(),
                ('A' + index).toString(),
                label,
                image.takeIf { layout == QuestionLayout.IMAGE_CHOICES },
            )
        },
    )
}

private val OPENED = Instant.parse("2026-12-10T09:00:00Z")
private val DEADLINE = OPENED.plusSeconds(20)
private val COUNTDOWN_END = OPENED.plusSeconds(3)

private val BOARD_PHASE = UUID(0, 10)
private val SUMMARY_PHASE = UUID(0, 11)
private val SAMPLE_PHASE = UUID(0, 3)
private val SAMPLE_INSTANCE = UUID(0, 4)
private val SAMPLE_QUESTION = UUID(0, 5)
private val SAMPLE_PLAYER = UUID(0, 6)
private const val SAMPLE_SCORE = 2_000L
private const val SAMPLE_POINTS = 250L
private const val SAMPLE_INDEX = 3
private const val SAMPLE_TOTAL = 12
private const val SAMPLE_CORRECT = 8
private const val SAMPLE_ANSWERED = 10
private const val SAMPLE_STREAK = 4

private val SAMPLE_STANDINGS = listOf(
    GameStanding(SAMPLE_PLAYER, "Лена", 1, SAMPLE_SCORE + SAMPLE_POINTS),
    GameStanding(UUID(0, 7), "Миша", 2, 1_800L),
    GameStanding(UUID(0, 8), "Ира", 3, 1_500L),
    GameStanding(UUID(0, 9), "Костя", 4, 1_300L),
)
