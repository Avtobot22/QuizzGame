package com.quizzgame.feature.library.tv.ui.tags

object TvLibraryTags {
    const val ROOT = "tv_library"
    const val SIGN_IN = "tv_library_sign_in"
    const val REFRESH = "tv_library_refresh"
    const val RESTORE = "tv_library_restore"
    const val CATALOG_TILE = "tv_library_catalog_tile"

    fun entry(id: String): String = "tv_library_entry_$id"
}
