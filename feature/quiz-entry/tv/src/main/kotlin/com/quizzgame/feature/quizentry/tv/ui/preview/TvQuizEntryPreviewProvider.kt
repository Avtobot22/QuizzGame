package com.quizzgame.feature.quizentry.tv.ui.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.presentation.ErrorCopyKey
import com.quizzgame.core.error.presentation.ErrorPresentationSpec
import com.quizzgame.core.error.presentation.ErrorSurface
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.feature.quizentry.tv.presentation.TvQuizEntryState
import com.quizzgame.shared.catalog.domain.entity.CatalogBadge
import com.quizzgame.shared.catalog.domain.entity.GameMode
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.ModeAccess
import com.quizzgame.shared.catalog.domain.entity.ModeAccessStatus
import com.quizzgame.shared.catalog.domain.entity.PassingStatus
import com.quizzgame.shared.catalog.domain.entity.QuizEntry
import com.quizzgame.shared.catalog.domain.entity.QuizUserState

internal class TvQuizEntryPreviewProvider : PreviewParameterProvider<TvQuizEntryState> {
    private val entry = QuizEntry(
        entryId = "preview-quiz",
        title = "Кино и сериалы",
        subtitle = "Для знатоков большого экрана",
        description = "Узнайте любимые фильмы по героям, сюжетам и неожиданным фактам.",
        cover = MediaSpec.Asset("quiz.cover.cinema"),
        badge = CatalogBadge("Новинка", true, null, null),
        user = QuizUserState(true, 0.0, PassingStatus.NOT_STARTED),
        available = true,
        modes = listOf(
            GameMode(
                id = GameModeId.Friends,
                title = "С друзьями",
                description = null,
                icon = null,
                available = true,
                requiresAuthentication = false,
                access = ModeAccess(ModeAccessStatus.FREE),
                offerKinds = emptySet(),
            ),
        ),
        requiresAuthentication = false,
        questionCount = 20,
        durationSeconds = 900,
        actionTitle = "Начать игру",
    )

    override val values: Sequence<TvQuizEntryState> = sequenceOf(
        TvQuizEntryState.Loading,
        TvQuizEntryState.Error(
            ErrorPresentationSpec(
                ErrorSurface.BLOCKING,
                ErrorCopyKey.CONNECTION_PROBLEM,
                actions = listOf(ErrorActionKind.RETRY),
            ),
        ),
        TvQuizEntryState.Content(entry),
        TvQuizEntryState.Content(entry.copy(title = "Большой квиз о фильмах, которые мы пересматриваем каждый год")),
        TvQuizEntryState.Content(
            entry.copy(available = false, actionTitle = null, badge = null, cover = MediaSpec.Placeholder),
        ),
        TvQuizEntryState.Content(entry.copy(requiresAuthentication = true, actionTitle = "Войти для запуска")),
        TvQuizEntryState.Content(entry.copy(user = QuizUserState(true, 0.45, PassingStatus.IN_PROGRESS))),
        TvQuizEntryState.Content(entry.copy(user = QuizUserState(false, 1.0, PassingStatus.COMPLETED))),
    )
}
