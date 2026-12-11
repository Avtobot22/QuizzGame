package com.quizzgame.feature.play.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizzgame.core.designsystem.mobile.QuizzButton
import com.quizzgame.core.designsystem.mobile.QuizzButtonStyle
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.QuizzProfileAvatar
import com.quizzgame.core.ui.tokens.withTabularNumbers
import com.quizzgame.feature.play.mobile.R
import com.quizzgame.feature.play.mobile.presentation.MobilePlayIntent
import com.quizzgame.feature.play.mobile.presentation.MobilePlayJoinIdentity
import com.quizzgame.feature.play.mobile.presentation.MobilePlayState
import com.quizzgame.feature.play.mobile.presentation.MobilePlayValidation
import com.quizzgame.feature.play.mobile.ui.tags.MobilePlayTags
import com.quizzgame.shared.room.domain.entity.result.RoomFailureReason
import com.quizzgame.core.ui.R as UiR
import com.quizzgame.shared.room.R as RoomR

@Composable
internal fun MobilePlayConnection(
    state: MobilePlayState,
    onIntent: (MobilePlayIntent) -> Unit,
    onScan: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    showActiveGameBanner: Boolean = false,
) {
    if (showActiveGameBanner && state.activeRoom != null) return
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state.activeRoom != null) {
            QuizzButton(
                { onIntent(MobilePlayIntent.Resume) },
                Modifier.fillMaxWidth().testTag(MobilePlayTags.RESUME),
            ) { Text(stringResource(RoomR.string.room_resume)) }
        } else {
            val keyboard = LocalSoftwareKeyboardController.current
            val canConnect = !state.joining && state.retryAfter == 0L && !state.checkingIdentity
            val submit = {
                if (canConnect) {
                    keyboard?.hide()
                    onPlay()
                }
            }
            MobilePlayFields(state, onIntent, submit)
            MobilePlayFeedback(state)
            MobilePlaySubmit(submit, canConnect, state.joining)
            MobilePlayQrOption(onScan, enabled = !state.joining)
        }
    }
}

@Composable
private fun MobilePlaySubmit(onPlay: () -> Unit, enabled: Boolean, joining: Boolean) {
    QuizzButton(onPlay, Modifier.fillMaxWidth().testTag(MobilePlayTags.CONNECT), enabled = enabled) {
        if (joining) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp).clearAndSetSemantics {},
                color = LocalContentColor.current,
                strokeWidth = 2.dp,
            )
            Spacer(Modifier.size(8.dp))
        }
        Text(
            stringResource(if (joining) R.string.play_joining else R.string.play_join),
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

@Composable
private fun MobilePlayFields(
    state: MobilePlayState,
    onIntent: (MobilePlayIntent) -> Unit,
    onSubmit: () -> Unit,
) {
    val focus = LocalFocusManager.current
    val codeError = state.validation == MobilePlayValidation.CODE
    OutlinedTextField(
        state.code,
        { onIntent(MobilePlayIntent.EditCode(it)) },
        Modifier.fillMaxWidth().testTag(MobilePlayTags.CODE),
        label = { Text(stringResource(R.string.play_code)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = if (state.showNickname) ImeAction.Next else ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(
            onNext = { focus.moveFocus(FocusDirection.Down) },
            onDone = { onSubmit() },
        ),
        textStyle = MaterialTheme.typography.headlineSmall.withTabularNumbers().copy(letterSpacing = 2.sp),
        shape = MaterialTheme.shapes.medium,
        enabled = !state.joining,
        isError = codeError,
        supportingText = if (codeError) {
            { MobilePlayValidationText(stringResource(R.string.play_invalid_code)) }
        } else {
            null
        },
    )
    val profileName = state.profileName
    when {
        profileName != null -> MobilePlayProfileName(profileName)
        state.showNickname -> NicknameField(state, onIntent, onSubmit)
        else -> Text(
            stringResource(R.string.play_loading_profile),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun NicknameField(
    state: MobilePlayState,
    onIntent: (MobilePlayIntent) -> Unit,
    onSubmit: () -> Unit,
) {
    val error = when {
        state.validation == MobilePlayValidation.NICKNAME -> R.string.play_invalid_nickname
        state.failure?.reason == RoomFailureReason.NAME_TAKEN -> R.string.play_nickname_taken
        else -> null
    }
    OutlinedTextField(
        state.nickname,
        { onIntent(MobilePlayIntent.EditNickname(it)) },
        Modifier.fillMaxWidth().testTag(MobilePlayTags.NICKNAME),
        label = { Text(stringResource(R.string.play_nickname)) },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        enabled = !state.joining,
        isError = error != null,
        trailingIcon = if (state.identity == MobilePlayJoinIdentity.Guest) {
            { NicknameSuggestion(onIntent, enabled = !state.joining) }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
        supportingText = error?.let { label -> { MobilePlayValidationText(stringResource(label)) } },
    )
}

@Composable
private fun NicknameSuggestion(onIntent: (MobilePlayIntent) -> Unit, enabled: Boolean) {
    IconButton({ onIntent(MobilePlayIntent.SuggestNickname) }, enabled = enabled) {
        Icon(painterResource(UiR.drawable.ic_quizz_refresh), stringResource(R.string.play_suggest_nickname))
    }
}

@Composable
private fun MobilePlayProfileName(name: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        QuizzProfileAvatar(
            name,
            colors.secondaryContainer,
            colors.onSecondaryContainer,
            MaterialTheme.typography.titleSmall,
            Modifier.size(40.dp),
        )
        Text(
            stringResource(R.string.play_signed_in_as, name),
            Modifier.weight(1f).testTag(MobilePlayTags.PROFILE_NAME),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
internal fun MobilePlayValidationText(message: String) {
    Text(
        message,
        Modifier.testTag(MobilePlayTags.VALIDATION).semantics { liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
    )
}

@Composable
private fun MobilePlayQrOption(onScan: () -> Unit, enabled: Boolean) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(Modifier.weight(1f))
        Text(
            stringResource(R.string.play_or),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
        HorizontalDivider(Modifier.weight(1f))
    }
    QuizzButton(
        onScan,
        Modifier.fillMaxWidth().testTag(MobilePlayTags.SCAN),
        style = QuizzButtonStyle.TONAL,
        enabled = enabled,
    ) {
        QuizzIconLabel(UiR.drawable.ic_quizz_scan, tint = LocalContentColor.current) {
            Text(stringResource(R.string.play_scan))
        }
    }
}
