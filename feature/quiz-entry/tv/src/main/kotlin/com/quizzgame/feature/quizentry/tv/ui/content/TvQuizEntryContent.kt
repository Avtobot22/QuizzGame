package com.quizzgame.feature.quizentry.tv.ui.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import com.quizzgame.core.designsystem.tv.media.QuizzTvBackdrop
import com.quizzgame.core.designsystem.tv.media.themeColor
import com.quizzgame.core.ui.media.quizzArtworkSurface
import com.quizzgame.core.ui.tokens.QuizzTvLayout
import com.quizzgame.feature.quizentry.tv.ui.TvQuizEntryBack
import com.quizzgame.feature.quizentry.tv.ui.tags.TvQuizEntryTags
import com.quizzgame.shared.catalog.domain.entity.QuizEntry

@Composable
internal fun TvQuizEntryContent(
    entry: QuizEntry,
    onBack: () -> Unit,
    modifier: Modifier,
    onModes: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(modifier.fillMaxSize().testTag(TvQuizEntryTags.CONTENT)) {
        val surface = quizzArtworkSurface(colors.background, entry.accentColor.themeColor(colors.background))
        QuizzTvBackdrop(entry.cover, Modifier.matchParentSize(), surface, fullBleed = true)
        Column(Modifier.fillMaxSize().padding(QuizzTvLayout.screenInset.dp)) {
            TvQuizEntryBack(onBack, requestFocus = !entry.available)
            Column(
                Modifier.weight(1f, fill = false).fillMaxWidth(0.46f).verticalScroll(rememberScrollState())
                    .padding(top = QuizzTvLayout.detailHeaderGap.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TvQuizEntryDetails(entry)
            }
            TvEntryModeAction(entry, onModes, Modifier.padding(top = 20.dp))
        }
    }
}
