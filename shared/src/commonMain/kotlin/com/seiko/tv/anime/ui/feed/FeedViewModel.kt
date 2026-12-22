package com.seiko.tv.anime.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seiko.tv.anime.data.model.anime.AnimeTab
import com.seiko.tv.anime.data.repository.AnimeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import co.touchlab.kermit.Logger

class FeedViewModel(
  repository: AnimeRepository
) : ViewModel() {

  val tabs: StateFlow<List<AnimeTab>> = repository.getTabs()
    .catch { Logger.w(it) { "Feed tabs error: " } }
    .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}
