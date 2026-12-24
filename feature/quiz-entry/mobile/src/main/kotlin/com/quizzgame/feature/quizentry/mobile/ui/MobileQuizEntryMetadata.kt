package com.quizzgame.feature.quizentry.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzMobileFact
import com.quizzgame.feature.quizentry.mobile.R
import com.quizzgame.shared.catalog.domain.entity.QuizEntry
import com.quizzgame.core.ui.R as UiR

@Composable
internal fun MobileQuizEntryMetadata(entry: QuizEntry) {
    if (entry.questionCount == null && entry.durationSeconds == null) return
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        entry.questionCount?.let {
            val label = pluralStringResource(R.plurals.entry_questions, it, it)
            QuizzMobileFact(UiR.drawable.ic_quizz_quiz, label)
        }
        entry.durationSeconds?.let {
            val minutes = (it + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE
            QuizzMobileFact(
                UiR.drawable.ic_quizz_clock,
                pluralStringResource(R.plurals.entry_minutes, minutes, minutes),
            )
        }
    }
}

private const val SECONDS_PER_MINUTE = 60
