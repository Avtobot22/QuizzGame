package com.quizzgame.feature.gamemode.tv.ui.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.feature.gamemode.tv.presentation.GameModeSelectionState
import com.quizzgame.shared.catalog.domain.entity.GameMode
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.ModeAccess
import com.quizzgame.shared.catalog.domain.entity.ModeAccessStatus
import com.quizzgame.shared.catalog.domain.entity.OfferKind
import com.quizzgame.shared.catalog.domain.entity.PassingStatus
import com.quizzgame.shared.catalog.domain.entity.QuizEntry
import com.quizzgame.shared.catalog.domain.entity.QuizUserState
import com.quizzgame.shared.quizentry.domain.entity.QuizEntryResult
import java.time.Instant

internal class GameModeSelectionPreviewProvider : PreviewParameterProvider<GameModeSelectionState> {
    override val values: Sequence<GameModeSelectionState> = sequenceOf(
        GameModeSelectionState(),
        GameModeSelectionState(QuizEntryResult.Failed(AppFailure.InvalidServerData)),
        GameModeSelectionState(QuizEntryResult.Loaded(entry(emptyList()))),
        GameModeSelectionState(QuizEntryResult.Loaded(entry(modes))),
        GameModeSelectionState(QuizEntryResult.Loaded(entry(modes).copy(cover = MediaSpec.Placeholder))),
        GameModeSelectionState(QuizEntryResult.Loaded(entry(modes)), selection = BackendMode),
    )
}

internal val BackendMode = GameModeId("teamTrivia")

private val modes = listOf(
    GameMode(
        GameModeId("classic"),
        "Командная игра",
        "Отвечайте на вопросы вместе.",
        null,
        available = true,
        requiresAuthentication = false,
        access = ModeAccess(ModeAccessStatus.FREE),
        offerKinds = emptySet(),
    ),
    GameMode(
        BackendMode,
        "Турнир",
        "Две команды, три раунда.",
        null,
        available = true,
        requiresAuthentication = true,
        access = ModeAccess(ModeAccessStatus.PURCHASE_REQUIRED),
        offerKinds = setOf(OfferKind.BUY, OfferKind.RENT),
    ),
    GameMode(
        GameModeId("season"),
        "Сезонная игра",
        null,
        null,
        available = false,
        requiresAuthentication = false,
        access = ModeAccess(ModeAccessStatus.UNAVAILABLE),
        offerKinds = emptySet(),
    ),
    GameMode(
        GameModeId("marathon"),
        "Марафон",
        null,
        null,
        available = true,
        requiresAuthentication = true,
        access = ModeAccess(ModeAccessStatus.RENTAL_ACTIVE, Instant.parse("2026-12-03T15:00:00Z")),
        offerKinds = emptySet(),
    ),
)

private fun entry(modes: List<GameMode>) = QuizEntry(
    entryId = "78e2b5b5-05e6-43f5-9580-2e88ec713002",
    title = "Космос",
    cover = MediaSpec.Asset("quiz.cover.space"),
    subtitle = "Планеты, звёзды и открытия о Вселенной.",
    questionCount = 30,
    user = QuizUserState(false, 0.0, PassingStatus.NOT_STARTED),
    available = true,
    requiresAuthentication = false,
    modes = modes,
)
