package com.quizzgame.feature.library.mobile.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quizzgame.feature.library.mobile.presentation.MobileLibraryViewModel

/** Точка входа в библиотеку текущего пользователя. */
@Composable
fun MobileLibraryScreen(
    onSignIn: () -> Unit,
    onEntry: (String) -> Unit,
    onCatalog: () -> Unit = {},
) {
    val viewModel: MobileLibraryViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    MobileLibraryContent(state, viewModel::onIntent, onSignIn, onEntry, onCatalog)
}
