package com.quizzgame.feature.account.mobile.ui.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzButton
import com.quizzgame.core.designsystem.mobile.QuizzMobileSkeleton
import com.quizzgame.core.designsystem.mobile.QuizzNoticeAction
import com.quizzgame.core.designsystem.mobile.QuizzNoticeBanner
import com.quizzgame.core.ui.QuizzProfileAvatar
import com.quizzgame.core.ui.QuizzProfileIdentity
import com.quizzgame.core.ui.QuizzProfilePanel
import com.quizzgame.core.ui.QuizzProfileSkeleton
import com.quizzgame.core.ui.status.QuizzNoticeTone
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.feature.account.mobile.R
import com.quizzgame.feature.account.mobile.ui.tags.MobileProfileTags
import com.quizzgame.shared.account.domain.entity.PlayerNickname
import com.quizzgame.shared.account.domain.entity.PlayerProfile
import com.quizzgame.core.ui.R as UiR

@Composable
internal fun ProfileCard(
    profile: PlayerProfile,
    refreshing: Boolean,
    onRetry: () -> Unit,
    onSignIn: () -> Unit,
    onEditNickname: () -> Unit,
) {
    val user = (profile as? PlayerProfile.SignedIn)?.user
    val guest = profile == PlayerProfile.Guest
    if (!guest && user == null) {
        ProfileRecovery(refreshing, onRetry)
        return
    }
    val nickname = user?.displayName?.let(PlayerNickname::normalize)
    val title = stringResource(if (guest) R.string.mobile_profile_guest else R.string.mobile_profile_member)
    val identifier = user?.email ?: user?.phoneNumber
    val colors = MaterialTheme.colorScheme
    QuizzProfilePanel(colors.surfaceContainerLow, colors.primaryContainer, MaterialTheme.shapes.large) {
        QuizzProfileIdentity(avatar = {
            QuizzProfileAvatar(
                nickname,
                colors.primaryContainer,
                colors.onPrimaryContainer,
                MaterialTheme.typography.titleLarge,
                Modifier.size(ProfileAvatarSize),
            )
        }) {
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            val subtitle = if (guest) stringResource(R.string.mobile_profile_guest_description) else identifier
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
        }
        if (guest) {
            QuizzButton(onSignIn, Modifier.fillMaxWidth().testTag(MobileProfileTags.SIGN_IN)) {
                Text(stringResource(R.string.mobile_profile_sign_in))
            }
        } else {
            ProfileNickname(nickname, !refreshing, onEditNickname)
        }
    }
}

@Composable
private fun ProfileNickname(nickname: String?, enabled: Boolean, onEdit: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.surfaceContainerLow,
    ) {
        Row(
            Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.profile_nickname_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    nickname ?: stringResource(R.string.profile_nickname_missing),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            IconButton(onEdit, Modifier.testTag(MobileProfileTags.EDIT_NICKNAME), enabled = enabled) {
                val label = if (nickname == null) R.string.profile_nickname_add else R.string.profile_nickname_edit
                Icon(painterResource(UiR.drawable.ic_quizz_edit), stringResource(label))
            }
        }
    }
}

@Composable
private fun ProfileRecovery(refreshing: Boolean, onRetry: () -> Unit) {
    QuizzNoticeBanner(
        tone = QuizzNoticeTone.ERROR,
        icon = QuizzStatusIcon.AUTH,
        actions = {
            QuizzNoticeAction(
                stringResource(R.string.mobile_profile_retry),
                QuizzStatusIcon.SYNC,
                onRetry,
                enabled = !refreshing,
            )
        },
    ) {
        Text(stringResource(R.string.mobile_profile_unavailable), style = MaterialTheme.typography.titleSmall)
        Text(
            stringResource(R.string.mobile_profile_retry_description),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
internal fun ProfileLoading() {
    QuizzMobileSkeleton(stringResource(R.string.mobile_profile_loading), Modifier.fillMaxWidth()) {
        QuizzProfileSkeleton(
            MaterialTheme.colorScheme.surfaceContainerLow,
            MaterialTheme.shapes.large,
            ProfileAvatarSize,
            64.dp,
            MaterialTheme.shapes.medium,
        )
    }
}

private val ProfileAvatarSize = 56.dp
