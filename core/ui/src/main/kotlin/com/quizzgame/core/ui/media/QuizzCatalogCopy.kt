package com.quizzgame.core.ui.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import com.quizzgame.core.ui.R
import com.quizzgame.core.ui.status.QuizzStatusIcon
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Показывает название из каталога или локализованную подпись, если название отсутствует. */
@Composable
fun quizzModeTitle(id: String, title: String?): String = title?.takeIf { it.isNotBlank() } ?: when (id) {
    "friends" -> stringResource(R.string.quizz_mode_friends)
    "turbo" -> stringResource(R.string.quizz_mode_turbo)
    else -> stringResource(R.string.quizz_mode_other)
}

/** Срок доступа форматируется в текущей локали интерфейса и часовом поясе устройства. */
@Composable
fun quizzAccessDateTime(time: Instant): String {
    val locale = LocalLocale.current.platformLocale
    val zone = ZoneId.systemDefault()
    val format = remember(locale, zone) {
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(locale).withZone(zone)
    }
    return remember(format, time) { format.format(time) }
}

/** Пиктограмма определяется по идентификатору режима каталога. */
fun quizzModeIcon(id: String): QuizzStatusIcon = when (id) {
    "friends", "classic" -> QuizzStatusIcon.PEOPLE
    "teamTrivia", "tournament" -> QuizzStatusIcon.TOURNAMENT
    "season", "seasonal" -> QuizzStatusIcon.CALENDAR
    "marathon" -> QuizzStatusIcon.CLOCK
    "turbo" -> QuizzStatusIcon.TURBO
    else -> QuizzStatusIcon.CATALOG
}
