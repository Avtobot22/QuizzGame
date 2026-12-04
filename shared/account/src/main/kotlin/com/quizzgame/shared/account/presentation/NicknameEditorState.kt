package com.quizzgame.shared.account.presentation

import com.quizzgame.shared.account.domain.entity.PlayerNickname

data class NicknameEditorState(
    val value: String,
    val saving: Boolean = false,
    val issue: Issue? = null,
    val savedNickname: String? = null,
) {
    enum class Issue { INVALID_NAME, ACCOUNT_CHANGED, SAVE_FAILURE }

    val canSave: Boolean
        get() = !saving && issue != Issue.ACCOUNT_CHANGED &&
            PlayerNickname.normalize(value)?.let { it != savedNickname } == true

    val characterCount: Int
        get() {
            val normalized = PlayerNickname.normalize(value) ?: value.trim()
            return normalized.codePointCount(0, normalized.length)
        }

    override fun toString(): String = "NicknameEditorState(saving=$saving, issue=$issue)"
}
