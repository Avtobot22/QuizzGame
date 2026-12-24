package com.quizzgame.feature.game.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.quizzgame.core.designsystem.tv.QuizzTvButton
import com.quizzgame.core.designsystem.tv.QuizzTvButtonStyle
import com.quizzgame.core.navigation.focus.TvEntryFocus
import com.quizzgame.core.ui.QuizzIconLabel
import com.quizzgame.core.ui.status.QuizzStatusIcon
import com.quizzgame.feature.game.tv.ui.tags.TvGameTags
import com.quizzgame.shared.game.R
import com.quizzgame.shared.game.domain.entity.GameReveal
import com.quizzgame.shared.game.domain.entity.GameSnapshot
import com.quizzgame.shared.game.domain.entity.QuestionContent

@Composable
internal fun TvVoteLine(reveal: GameReveal, optionId: String) {
    val count = reveal.distribution[optionId] ?: return
    val names = reveal.voters[optionId].orEmpty()
    val ink = LocalContentColor.current
    Row(
        Modifier.testTag(TvGameTags.VOTES + optionId),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuizzIconLabel(
            QuizzStatusIcon.PEOPLE.resource,
            Modifier.background(ink.copy(alpha = 0.1f), CircleShape)
                .padding(horizontal = 8.dp, vertical = 2.dp),
            iconSize = 18.dp,
            tint = ink,
        ) {
            Text(stringResource(R.string.game_vote_count, count), style = MaterialTheme.typography.labelLarge)
        }
        if (names.isNotEmpty()) {
            Text(
                names.joinToString { it.name },
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun TvVoteDetails(snapshot: GameSnapshot?) {
    val reveal = snapshot?.reveal ?: return
    val question = snapshot.question ?: return
    if (reveal.voters.values.none { it.isNotEmpty() }) return
    var open by remember(question.instanceId) { mutableStateOf(false) }
    val trigger = remember { FocusRequester() }
    QuizzTvButton(
        { open = true },
        Modifier.focusRequester(trigger).testTag(TvGameTags.VOTE_DETAILS),
        style = QuizzTvButtonStyle.QUIET,
    ) {
        val accent = MaterialTheme.colorScheme.primary
        QuizzIconLabel(QuizzStatusIcon.PEOPLE.resource, iconSize = 22.dp, tint = accent) {
            Text(stringResource(R.string.game_votes), color = accent)
        }
    }
    if (!open) return
    TvVoteDialog(question, reveal) {
        open = false
        trigger.requestFocus()
    }
}

@Composable
private fun TvVoteDialog(question: QuestionContent, reveal: GameReveal, dismiss: () -> Unit) {
    Dialog(onDismissRequest = dismiss) {
        val close = remember { FocusRequester() }
        Surface(Modifier.widthIn(max = 560.dp), shape = MaterialTheme.shapes.extraLarge) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.game_votes), style = MaterialTheme.typography.headlineSmall)
                LazyColumn(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    question.options.forEach { option ->
                        val voters = reveal.voters[option.id].orEmpty()
                        if (voters.isNotEmpty()) {
                            item(key = option.id) {
                                Text(
                                    listOfNotNull(option.label, option.text).joinToString(" · "),
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            }
                            items(voters, key = { option.id + ":" + it.playerId }) { TvVoterName(it.name) }
                        }
                    }
                }
                QuizzTvButton(dismiss, Modifier.focusRequester(close)) { Text(stringResource(R.string.game_dismiss)) }
            }
        }
        TvEntryFocus(close)
    }
}

@Composable
private fun TvVoterName(name: String) {
    var focused by remember { mutableStateOf(false) }
    val border = if (focused) MaterialTheme.colorScheme.primary else Color.Transparent
    Text(
        name,
        Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }.focusable()
            .border(2.dp, border, MaterialTheme.shapes.small).padding(8.dp),
        style = MaterialTheme.typography.titleMedium,
    )
}
