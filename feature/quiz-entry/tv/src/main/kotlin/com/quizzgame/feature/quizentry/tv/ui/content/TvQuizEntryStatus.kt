package com.quizzgame.feature.quizentry.tv.ui.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.QuizzProgressTrack
import com.quizzgame.feature.quizentry.tv.R
import com.quizzgame.feature.quizentry.tv.ui.tags.TvQuizEntryTags
import com.quizzgame.shared.catalog.domain.entity.PassingStatus
import com.quizzgame.shared.catalog.domain.entity.QuizUserState
import java.text.NumberFormat
import com.quizzgame.core.ui.R as UiR

@Composable
internal fun TvQuizEntryStatus(user: QuizUserState) {
    when (user.status) {
        PassingStatus.NOT_STARTED -> Unit
        PassingStatus.IN_PROGRESS -> TvQuizEntryProgress(user.progress)
        PassingStatus.COMPLETED   -> TvQuizEntryCompleted()
    }
}

@Composable
private fun TvQuizEntryProgress(progress: Double) {
    val colors = MaterialTheme.colorScheme
    val locale = LocalConfiguration.current.locales[0]
    val percent = remember(locale, progress) { NumberFormat.getPercentInstance(locale).format(progress) }
    Column(
        Modifier.widthIn(max = 280.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.quiz_entry_in_progress),
                Modifier.weight(1f),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                percent,
                Modifier.clearAndSetSemantics {},
                color = colors.primary,
                style = MaterialTheme.typography.labelLarge,
            )
        }
        QuizzProgressTrack(
            progress.toFloat(),
            SolidColor(colors.primary),
            colors.surfaceVariant,
            Modifier.testTag(TvQuizEntryTags.PROGRESS),
            height = 5.dp,
        )
    }
}

@Composable
private fun TvQuizEntryCompleted() {
    val colors = MaterialTheme.colorScheme
    QuizzIconLabel(
        UiR.drawable.ic_quizz_trophy,
        Modifier.testTag(TvQuizEntryTags.COMPLETED),
        tint = colors.tertiary,
    ) {
        Text(
            stringResource(R.string.quiz_entry_completed),
            color = colors.onSurface,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}
