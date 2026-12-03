package com.quizzgame.core.ui.media

/** Подпись текущего состояния и признак незавершённой операции без измеримого прогресса. */
data class GameTransitionStatus(val title: String, val detail: String? = null, val inProgress: Boolean = false)
