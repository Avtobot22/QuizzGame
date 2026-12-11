package com.quizzgame.shared.game.presentation.preview

import com.quizzgame.core.media.MediaSpec
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.game.domain.entity.AnswerInteraction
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
import com.quizzgame.shared.game.domain.entity.HostCheckpoint
import com.quizzgame.shared.game.domain.entity.HostPresence
import com.quizzgame.shared.game.domain.entity.HostWait
import com.quizzgame.shared.game.domain.entity.InputTopology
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
        GameUiState(base.copy(snapshot = base.snapshot?.copy(question = sampleQuestion(layout))))
    }
    val snapshot = requireNotNull(base.snapshot)
    val final = sampleFinal(snapshot, tv)
    val waiting = snapshot.copy(
        phase = GamePhase.WAITING_FOR_HOST,
        question = null,
        waitingForHost = HostWait(DEADLINE, HostCheckpoint.PREPARING),
    )
    val reveal = snapshot.copy(
        phase = GamePhase.REVEAL,
        reveal = GameReveal(setOf("гималаи"), "Эверест находится в Гималаях.", emptyMap(), 0),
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
    val sessions = listOf(countdown, reveal) + paused + listOf(final, soloStanding)
    val errors = listOf(
        base.copy(connection = GameConnectionState.RECONNECTING, anchor = null),
        GameState(connection = GameConnectionState.INCOMPATIBLE),
        GameState(connection = GameConnectionState.MEMBERSHIP_ENDED),
    )
    val gameStates = sessions.map {
        GameUiState(base.copy(snapshot = it, presenceReady = it.permissions.canResume))
    }
    val selections = if (tv) emptyList() else mobileAnswerPreviews(base, snapshot)
    return (listOf(GameUiState()) + questions + gameStates + errors.map { GameUiState(it) } + selections).asSequence()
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

private fun sampleFinal(snapshot: GameSnapshot, tv: Boolean) = snapshot.copy(
    phase = GamePhase.FINISHED,
    question = null,
    self = if (tv) null else GameSelf(SAMPLE_PLAYER, SAMPLE_SCORE, null, null),
    result = GameResult(
        OPENED,
        "completed",
        SAMPLE_STANDINGS,
        SAMPLE_TOTAL,
        false,
        if (tv) null else GameStatistics(SAMPLE_CORRECT, SAMPLE_TOTAL, SAMPLE_STREAK),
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
        self = null,
        reveal = null,
        leaderboard = null,
        result = null,
        hostPresence = null,
        waitingForHost = null,
    ),
    connection = GameConnectionState.LIVE,
    anchor = GameTimeAnchor(OPENED.toEpochMilli(), Long.MAX_VALUE, 0),
    foreground = true,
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

private val SAMPLE_PHASE = UUID(0, 3)
private val SAMPLE_INSTANCE = UUID(0, 4)
private val SAMPLE_QUESTION = UUID(0, 5)
private val SAMPLE_PLAYER = UUID(0, 6)
private const val SAMPLE_SCORE = 2_000L
private const val SAMPLE_INDEX = 3
private const val SAMPLE_TOTAL = 12
private const val SAMPLE_CORRECT = 8
private const val SAMPLE_STREAK = 4

private val SAMPLE_STANDINGS = listOf(
    GameStanding(SAMPLE_PLAYER, "Лена", 1, SAMPLE_SCORE),
    GameStanding(UUID(0, 7), "Миша", 2, 1_800L),
    GameStanding(UUID(0, 8), "Ира", 3, 1_500L),
    GameStanding(UUID(0, 9), "Костя", 4, 1_300L),
)
