package com.seiko.tv.anime.ui.player

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seiko.compose.player.VideoPlayerSource
import com.seiko.tv.anime.data.repository.AnimeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import co.touchlab.kermit.Logger

class PlayerViewModel(
    uri: String,
    repository: AnimeRepository,
) : ViewModel() {

    val video: StateFlow<VideoPlayerSource?> = repository.getVideo(uri)
        .map { VideoPlayerSource.Network(it.playUrl) }
        .catch { Logger.w(it) { "Player animeVideo error: " } }
        .stateIn(viewModelScope, SharingStarted.Lazily, null)
}

@Composable
fun playerViewModel(uri: String): PlayerViewModel {
    return koinViewModel {
        parametersOf(uri)
    }
}
