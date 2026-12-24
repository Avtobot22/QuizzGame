package com.quizzgame.feature.game.tv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.quizzgame.core.media.MediaSpec
import com.quizzgame.shared.quizentry.domain.entity.QuizEntryResult
import com.quizzgame.shared.quizentry.domain.usecase.LoadQuizEntryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@Composable
internal fun rememberGameCover(id: UUID?): MediaSpec? {
    val owner: TvActiveGameCoverViewModel = hiltViewModel()
    val selection by owner.cover.collectAsStateWithLifecycle()
    LaunchedEffect(id) { owner.load(id) }
    return selection.second.takeIf { selection.first == id }
}

@HiltViewModel
internal class TvActiveGameCoverViewModel @Inject constructor(private val loadQuizEntryUseCase: LoadQuizEntryUseCase) :
    ViewModel() {
    private val artwork = MutableStateFlow<Pair<UUID?, MediaSpec?>>(null to null)
    val cover = artwork.asStateFlow()
    private var job: kotlinx.coroutines.Job? = null

    fun load(id: UUID?) {
        if (id == artwork.value.first) return
        job?.cancel()
        artwork.value = id to null
        if (id != null) {
            job = viewModelScope.launch {
                val entry = loadQuizEntryUseCase(id.toString()) as? QuizEntryResult.Loaded
                artwork.value = id to entry?.content?.cover
            }
        }
    }
}
