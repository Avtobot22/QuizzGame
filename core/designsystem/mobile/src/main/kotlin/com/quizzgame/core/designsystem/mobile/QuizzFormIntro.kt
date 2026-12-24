package com.quizzgame.core.designsystem.mobile

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.quizzgame.core.ui.QuizzAuthArtwork
import com.quizzgame.core.ui.tokens.QuizzIdentityDimensions

/** Заголовок формы с фирменной иллюстрацией и краткой инструкцией. */
@Composable
fun QuizzFormIntro(
    title: String,
    supporting: String?,
    @DrawableRes icon: Int?,
    modifier: Modifier = Modifier,
    stepIndicator: (@Composable () -> Unit)? = null,
    artwork: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val container = if (artwork != null || icon != null) {
        modifier.quizzMobileHighlight().padding(16.dp)
    } else {
        modifier
    }
    Column(
        container.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (artwork != null) {
            artwork()
        } else if (icon != null) {
            QuizzAuthArtwork(
                icon,
                colors.primary,
                colors.tertiary,
                QuizzIdentityDimensions.mobileArtwork.dp,
                QuizzIdentityDimensions.mobileArtworkIcon.dp,
            )
        }
        stepIndicator?.invoke()
        Column(
            Modifier.widthIn(max = 320.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                title,
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            if (supporting != null) {
                Text(
                    supporting,
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
