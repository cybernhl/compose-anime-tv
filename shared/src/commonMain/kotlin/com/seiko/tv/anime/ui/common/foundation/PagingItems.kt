package com.seiko.tv.anime.ui.common.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest

/**
 * Minimal multiplatform replacement for paging-compose's LazyPagingItems,
 * built on paging-common's [PagingDataPresenter] (the official
 * paging-compose artifact is Android-only).
 */
class PagingItems<T : Any> internal constructor() {

  private val presenter = object : PagingDataPresenter<T>() {
    override suspend fun presentPagingDataEvent(event: PagingDataEvent<T>) {
      itemCount = snapshot().size
    }
  }

  var itemCount: Int by mutableStateOf(0)
    private set

  var loadState: CombinedLoadStates by mutableStateOf(
    CombinedLoadStates(
      refresh = LoadState.Loading,
      prepend = LoadState.NotLoading(endOfPaginationReached = false),
      append = LoadState.NotLoading(endOfPaginationReached = false),
      source = LoadStates(
        refresh = LoadState.Loading,
        prepend = LoadState.NotLoading(endOfPaginationReached = false),
        append = LoadState.NotLoading(endOfPaginationReached = false),
      ),
      mediator = null,
    )
  )
    private set

  operator fun get(index: Int): T? {
    // Accessing an item is what triggers page loads in PagingDataPresenter.
    presenter.get(index)
    return presenter.snapshot()[index]
  }

  fun refresh() = presenter.refresh()

  fun retry() = presenter.retry()

  internal suspend fun collect(flow: Flow<PagingData<T>>) {
    flow.collectLatest { pagingData ->
      presenter.collectFrom(pagingData)
    }
  }

  internal suspend fun observeLoadState() {
    presenter.loadStateFlow.collect { states ->
      if (states != null) loadState = states
      itemCount = presenter.snapshot().size
    }
  }

  internal fun syncItemCount() {
    itemCount = presenter.snapshot().size
  }
}

@Composable
fun <T : Any> Flow<PagingData<T>>.collectAsPagingItems(): PagingItems<T> {
  val items = remember { PagingItems<T>() }
  LaunchedEffect(this) {
    items.collect(this@collectAsPagingItems)
  }
  LaunchedEffect(items) {
    items.observeLoadState()
  }
  // Snapshot size can change without a load-state emission; resync on
  // recomposition driven by loadState changes.
  items.syncItemCount()
  return items
}
