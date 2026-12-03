package com.quizzgame.feature.play.mobile.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quizzgame.core.designsystem.mobile.QuizzFormIntro
import com.quizzgame.core.ui.QuizzConnectionIllustration
import com.quizzgame.feature.play.mobile.R
import com.quizzgame.feature.play.mobile.ui.tags.MobilePlayTags

@Composable
internal fun MobilePlayIntro(hasRoom: Boolean, compact: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val illustration: (@Composable () -> Unit)? = if (compact) {
        null
    } else {
        { QuizzConnectionIllustration(colors.primary, colors.tertiary, Modifier.size(112.dp)) }
    }
    QuizzFormIntro(
        title = stringResource(if (hasRoom) R.string.play_resume_heading else R.string.play_heading),
        supporting = stringResource(if (hasRoom) R.string.play_resume_description else R.string.play_description),
        icon = null,
        modifier = modifier.testTag(MobilePlayTags.INTRO),
        artwork = illustration,
    )
}
