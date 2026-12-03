package com.quizzgame.feature.library.mobile.ui.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.quizzgame.core.error.failure.AppFailure
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.feature.library.mobile.presentation.MobileLibraryOperation
import com.quizzgame.feature.library.mobile.presentation.MobileLibraryState
import com.quizzgame.shared.catalog.domain.entity.GameModeId
import com.quizzgame.shared.catalog.domain.entity.GamePreview
import com.quizzgame.shared.catalog.domain.entity.ModeAccess
import com.quizzgame.shared.catalog.domain.entity.ModeAccessStatus
import com.quizzgame.shared.library.domain.entity.LibraryFailure
import com.quizzgame.shared.library.domain.entity.LibraryItem
import java.time.Instant

internal class MobileLibraryPreviewProvider : PreviewParameterProvider<MobileLibraryState> {
    override val values: Sequence<MobileLibraryState> = sequence {
        val entry = LibraryItem(
            "grant",
            "quiz",
            "Космос",
            setOf(GameModeId.Friends),
            ModeAccess(ModeAccessStatus.OWNED),
            false,
            GamePreview(cover = MediaSpec.Asset("quiz.cover.space")),
        )
        val rental = ModeAccess(ModeAccessStatus.RENTAL_ACTIVE, Instant.parse("2026-12-03T15:00:00Z"))
        val content = MobileLibraryState.Content(
            listOf(
                entry,
                entry.copy(
                    id = "rental",
                    entryId = "cinema",
                    title = "Кино и сериалы: от классики до современных премьер",
                    access = rental,
                    gamePreview = GamePreview(cover = MediaSpec.Asset("quiz.cover.cinema")),
                ),
                entry.copy(
                    id = "waiting",
                    entryId = "waiting-cinema",
                    title = "Мир кино",
                    access = ModeAccess(
                        ModeAccessStatus.RENTAL_READY,
                        activateBefore = Instant.parse("2026-12-18T19:00:00Z"),
                    ),
                    gamePreview = GamePreview(cover = MediaSpec.Asset("quiz.cover.cinema")),
                ),
            ),
        )
        val failure = LibraryFailure.Service(AppFailure.InvalidServerData)
        yield(MobileLibraryState.Loading)
        yield(MobileLibraryState.SignInRequired)
        yield(MobileLibraryState.Failed(failure))
        yield(MobileLibraryState.Content(emptyList()))
        yield(content)
        val withoutCovers = content.items.map { item ->
            item.copy(gamePreview = item.gamePreview?.copy(cover = MediaSpec.Placeholder))
        }
        yield(content.copy(items = withoutCovers))
        yield(content.copy(operation = MobileLibraryOperation.RESTORE))
        yield(content.copy(restored = true))
        yield(content.copy(nextCursor = "next", operation = MobileLibraryOperation.LOAD_MORE))
        yield(content.copy(problem = LibraryFailure.AccountConflict))
    }
}
