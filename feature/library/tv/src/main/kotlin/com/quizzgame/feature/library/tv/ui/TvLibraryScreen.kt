package com.quizzgame.feature.library.tv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quizzgame.feature.library.tv.presentation.TvLibraryViewModel

/** Точка входа в библиотеку текущего пользователя. */
@Composable
fun TvLibraryScreen(
    onSignIn: () -> Unit,
    onEntry: (String) -> Unit,
    requestFocus: Boolean = false,
    onCatalog: () -> Unit = {},
) {
    val viewModel: TvLibraryViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    TvLibraryContent(state, viewModel::onIntent, onSignIn, onEntry, requestFocus, onCatalog)
}
