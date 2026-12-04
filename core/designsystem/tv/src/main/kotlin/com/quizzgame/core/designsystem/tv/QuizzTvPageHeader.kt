package com.quizzgame.core.designsystem.tv

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.quizzgame.core.ui.R
import com.quizzgame.core.ui.tokens.QuizzTvLayout

/** Единое действие «Назад» для внутренних экранов TV. */
@Composable
fun QuizzTvBackButton(onBack: () -> Unit, modifier: Modifier = Modifier) {
    QuizzTvButton(onBack, modifier, style = QuizzTvButtonStyle.SECONDARY) {
        Icon(painterResource(R.drawable.ic_quizz_back), null, Modifier.size(18.dp))
        QuizzTvActionLabel(stringResource(R.string.quizz_action_back), Modifier.padding(start = 8.dp))
    }
}

@Composable
fun QuizzTvPageHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backModifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = QuizzTvLayout.screenInset.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuizzTvBackButton(onBack, backModifier)
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
    }
}
