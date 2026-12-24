package com.quizzgame.core.ui.status

import androidx.annotation.DrawableRes
import com.quizzgame.core.ui.R

/** Смысл декоративной пиктограммы. Доступное описание задаёт сопровождающий текст. */
enum class QuizzStatusIcon(@get:DrawableRes val resource: Int) {
    NETWORK(R.drawable.ic_quizz_status_network),
    SYNC(R.drawable.ic_quizz_refresh),
    LOCK(R.drawable.ic_quizz_lock),
    CLOCK(R.drawable.ic_quizz_clock),
    PAUSE(R.drawable.ic_quizz_pause),
    CHECK(R.drawable.ic_quizz_check),
    PEOPLE(R.drawable.ic_quizz_people),
    REMOVE_PLAYER(R.drawable.ic_quizz_remove_player),
    EXIT(R.drawable.ic_quizz_logout),
    SERVER(R.drawable.ic_quizz_status_server),
    AUTH(R.drawable.ic_quizz_status_auth),
    GENERIC(R.drawable.ic_quizz_status_generic),
    ROOM(R.drawable.ic_quizz_room),
    TURBO(R.drawable.ic_quizz_bolt),
    TOURNAMENT(R.drawable.ic_quizz_trophy),
    CALENDAR(R.drawable.ic_quizz_calendar),
    CATALOG(R.drawable.ic_quizz_quiz),
    LIBRARY(R.drawable.ic_quizz_library),
}
