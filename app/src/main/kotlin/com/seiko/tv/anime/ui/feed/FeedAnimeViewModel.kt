package com.seiko.tv.anime.ui.feed

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seiko.tv.anime.data.model.anime.AnimeGroup
import com.seiko.tv.anime.data.model.anime.AnimeTab
import com.seiko.tv.anime.data.repository.AnimeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import co.touchlab.kermit.Logger
class FeedAnimeViewModel(tab: AnimeTab,repository: AnimeRepository,) : ViewModel() {
    val animeList: StateFlow<List<AnimeGroup>> =
        repository.getFeeds(tab.uri).onEach { animeGroups ->
            Logger.e { "Show me FeedAnimeViewModel Tab [${tab.title}] received data. Number of groups: ${animeGroups.size}" }
            animeGroups.forEachIndexed { index, group ->
                Logger.withTag("FeedAnimeViewModel").d { "  Group ${index + 1}: '${group.title}' has ${group.animes.size} items." }
                group.animes.forEach { anime ->
                    Logger.withTag("FeedAnimeViewModel").d { "    - Anime: ${anime.title}, Image URL: ${anime.cover}" }
                }
            }
        }.catch {
            Logger.w(it) { "Feed animeList error: " }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}

@Composable
fun feedAnimeViewModel(tab: AnimeTab): FeedAnimeViewModel {
    return koinViewModel {
        parametersOf(tab)
    }
}