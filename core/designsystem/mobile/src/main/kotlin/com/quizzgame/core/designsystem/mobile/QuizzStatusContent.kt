package com.quizzgame.core.designsystem.mobile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.quizzgame.core.ui.QuizzConnectionIllustration
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.QuizzSceneIllustration
import com.quizzgame.core.ui.status.QuizzErrorPanel
import com.quizzgame.core.ui.status.QuizzNoticeTone
import com.quizzgame.core.ui.status.QuizzStatusDimensions
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.core.ui.status.quizzStatusIconMotion
import com.quizzgame.core.ui.tokens.QuizzDimensions

@Composable
fun QuizzStatusContent(
    modifier: Modifier = Modifier,
    tone: QuizzNoticeTone = QuizzNoticeTone.NEUTRAL,
    icon: QuizzStatusIcon? = null,
    actions: (@Composable () -> Unit)? = null,
    artwork: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    CompositionLocalProvider(LocalContentColor provides colors.onSurface) {
        Column(
            modifier.widthIn(max = QuizzStatusDimensions.mobileWidth.dp).padding(QuizzStatusDimensions.padding.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            if (artwork != null) {
                artwork()
            } else if (icon == QuizzStatusIcon.ROOM) {
                QuizzConnectionIllustration(colors.primary, colors.tertiary, Modifier.size(180.dp))
            } else if (icon != null) {
                QuizzSceneIllustration(colors.primary, colors.tertiary, Modifier.size(160.dp)) {
                    QuizzStatusSymbol(
                        icon,
                        Modifier.size(48.dp),
                        tone,
                    )
                }
            }
            Column(
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = content,
            )
            if (actions != null) {
                Box(contentAlignment = Alignment.Center) { actions() }
            }
        }
    }
}

@Composable
fun QuizzNoticeBanner(
    modifier: Modifier = Modifier,
    tone: QuizzNoticeTone = QuizzNoticeTone.INFORMATION,
    icon: QuizzStatusIcon? = null,
    actions: @Composable () -> Unit = {},
    trailing: (@Composable () -> Unit)? = null,
    compact: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    if (tone == QuizzNoticeTone.ERROR) {
        MobileErrorPanel(modifier, icon, actions, trailing, compact, content)
        return
    }
    val accent = if (tone == QuizzNoticeTone.NEUTRAL) colors.onSurfaceVariant else colors.primary
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = lerp(colors.surfaceContainerLow, accent, 0.045f),
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
    ) {
        Row(
            Modifier.heightIn(min = 56.dp).padding(horizontal = 12.dp, vertical = 10.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Box(
                    Modifier.size(30.dp).background(accent.copy(alpha = 0.11f), MaterialTheme.shapes.small),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(icon.resource),
                        null,
                        Modifier.size(18.dp).quizzStatusIconMotion(icon),
                        tint = accent,
                    )
                }
            }
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                content()
                actions()
            }
            trailing?.invoke()
        }
    }
}

@Composable
private fun MobileErrorPanel(
    modifier: Modifier,
    icon: QuizzStatusIcon?,
    actions: @Composable () -> Unit,
    trailing: (@Composable () -> Unit)?,
    compact: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    CompositionLocalProvider(LocalContentColor provides colors.onSurface) {
        QuizzErrorPanel(
            modifier,
            QuizzMobileLayout.contentCardShape,
            colors.surfaceContainerLow,
            colors.error,
            icon,
            inset = 12.dp,
            iconSize = 20.dp,
            stacked = compact,
            actions = actions,
            trailing = trailing,
            content = content,
        )
    }
}

/** Действие внутри уведомления, выровненное по тексту. */
@Composable
fun QuizzNoticeAction(label: String, icon: QuizzStatusIcon, onClick: () -> Unit, enabled: Boolean = true) {
    TextButton(
        onClick,
        Modifier.heightIn(min = QuizzDimensions.mobileMinTouchDp.dp),
        enabled = enabled,
        contentPadding = PaddingValues(end = 8.dp),
    ) {
        QuizzIconLabel(icon.resource, iconSize = 16.dp, tint = LocalContentColor.current) { Text(label) }
    }
}

@Composable
fun QuizzInlineMessage(
    modifier: Modifier = Modifier,
    tone: QuizzNoticeTone = QuizzNoticeTone.NEUTRAL,
    icon: QuizzStatusIcon? = null,
    actions: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    if (tone == QuizzNoticeTone.ERROR) {
        QuizzNoticeBanner(modifier, tone, icon, actions, content = content)
        return
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (icon != null) QuizzStatusSymbol(icon, Modifier.size(24.dp), tone)
        content()
        actions()
    }
}

@Composable
fun QuizzStatusSymbol(
    icon: QuizzStatusIcon,
    modifier: Modifier = Modifier,
    tone: QuizzNoticeTone = QuizzNoticeTone.NEUTRAL,
) {
    Icon(
        painterResource(icon.resource),
        contentDescription = null,
        modifier = modifier.size(QuizzStatusDimensions.mobileIcon.dp).quizzStatusIconMotion(icon),
        tint = if (tone == QuizzNoticeTone.ERROR) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.primary
        },
    )
}
