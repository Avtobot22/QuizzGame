package com.quizzgame.core.error.ui.mobile.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.quizzgame.core.error.presentation.ErrorActionKind
import com.quizzgame.core.error.presentation.ErrorPresentationSpec
import com.quizzgame.core.error.ui.common.presentation.errorUiModel

/** Локальная ошибка. Компактный вариант заполняет размеры карточки, заданные владельцем. */
@Composable
fun QuizzMobileErrorCard(
    spec: ErrorPresentationSpec,
    onAction: (ErrorActionKind) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val model = errorUiModel(spec)
    MobileErrorNotice(
        model.copy(message = errorSupportingMessage(model)),
        onAction,
        if (compact) modifier.fillMaxSize() else modifier,
        enabled = true,
        compact = compact,
    )
}
