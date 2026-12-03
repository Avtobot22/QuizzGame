package com.quizzgame.app.navigation

sealed interface AuthReturnTarget {
    data object Profile : AuthReturnTarget
    data object Home : AuthReturnTarget
    data object Library : AuthReturnTarget

    data class Commerce(
        val entryId: String,
        val modeId: String,
        val stage: CommerceStage,
        val quizTitle: String? = null,
        val modeTitles: Map<String, String> = emptyMap(),
        val fromLibrary: Boolean = false,
    ) : AuthReturnTarget {
        init { require(ENTRY_ID.matches(entryId) && ENTRY_ID.matches(modeId)) }
    }

    enum class CommerceStage { MODE, OFFER }

    data class JoinRoomDraft(val code: String, val nickname: String) : AuthReturnTarget

    data class QuizEntry(val entryId: String, val fromLibrary: Boolean = false) : AuthReturnTarget {
        init { require(ENTRY_ID.matches(entryId)) }
    }
}

private val ENTRY_ID = Regex("[A-Za-z0-9][A-Za-z0-9_-]{0,127}")
