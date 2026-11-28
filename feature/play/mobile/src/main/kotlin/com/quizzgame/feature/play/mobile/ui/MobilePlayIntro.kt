package com.quizzgame.feature.play.mobile.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.quizzgame.core.designsystem.mobile.QuizzFormIntro
import com.quizzgame.feature.play.mobile.R
import com.quizzgame.feature.play.mobile.ui.tags.MobilePlayTags
import com.quizzgame.core.ui.R as UiR

@Composable
internal fun MobilePlayIntro(hasRoom: Boolean, compact: Boolean, modifier: Modifier = Modifier) {
    QuizzFormIntro(
        title = stringResource(if (hasRoom) R.string.play_resume_heading else R.string.play_heading),
        supporting = stringResource(if (hasRoom) R.string.play_resume_description else R.string.play_description),
        icon = if (compact) null else UiR.drawable.ic_quizz_room,
        modifier = modifier.testTag(MobilePlayTags.INTRO),
    )
}
