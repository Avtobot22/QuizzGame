package com.quizzgame.feature.library.mobile.ui.tags

object MobileLibraryTags {
    const val ROOT = "mobile_library"
    const val SIGN_IN = "mobile_library_sign_in"
    const val RESTORE = "mobile_library_restore"

    fun loadingCard(index: Int): String = "mobile_library_loading_card_$index"

    fun entry(id: String): String = "mobile_library_entry_$id"
}
