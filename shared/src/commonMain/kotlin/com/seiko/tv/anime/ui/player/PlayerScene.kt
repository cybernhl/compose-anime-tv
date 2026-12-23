package com.seiko.tv.anime.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import chaintech.videoplayer.host.MediaPlayerEvent
import chaintech.videoplayer.host.MediaPlayerHost
import chaintech.videoplayer.model.VideoPlayerConfig
import chaintech.videoplayer.ui.video.VideoPlayerComposable
import com.seiko.compose.focuskit.handleBack
import com.seiko.tv.anime.LocalAppNavigator
import com.seiko.tv.anime.ui.common.foundation.LoadingState
import com.seiko.tv.anime.ui.common.foundation.TvSelectDialog

@Composable
fun PlayerScene(episode: String) {
  val viewModel = playerViewModel(episode)
  val source by viewModel.video.collectAsState()

  if (source == null) {
    LoadingState()
    return
  }

  val videoUrl = when (val s = source!!) {
    is com.seiko.compose.player.VideoPlayerSource.Network -> s.url
    is com.seiko.compose.player.VideoPlayerSource.Raw -> ""
  }
  val headers = when (val s = source!!) {
    is com.seiko.compose.player.VideoPlayerSource.Network -> s.headers
    is com.seiko.compose.player.VideoPlayerSource.Raw -> emptyMap()
  }

  var isPaused by remember { mutableStateOf(false) }

  val playerHost = remember(videoUrl) {
    MediaPlayerHost(
      mediaUrl = videoUrl,
      autoPlay = true,
      headers = headers.ifEmpty { null }
    ).apply {
      onEvent = { event ->
        when (event) {
          is MediaPlayerEvent.PauseChange -> {
            isPaused = event.isPaused
          }
          else -> {}
        }
      }
    }
  }

  var openDialog by remember { mutableStateOf(false) }
  var wasPlaying by remember { mutableStateOf(true) }

  Box(
    modifier = Modifier
      .handleBack {
        if (!openDialog) {
          openDialog = true
          wasPlaying = !isPaused
          playerHost.pause()
        }
      }
  ) {
    VideoPlayerComposable(
      modifier = Modifier.fillMaxSize(),
      playerHost = playerHost,
      playerConfig = VideoPlayerConfig(
        isSeekBarVisible = true,
        isDurationVisible = true,
        isAutoHideControlEnabled = true,
        enableBackButton = true,
        backActionCallback = {
          if (!openDialog) {
            openDialog = true
            wasPlaying = !isPaused
            playerHost.pause()
          }
        }
      )
    )

    if (openDialog) {
      val navController = LocalAppNavigator.current
      TvSelectDialog(
        text = "是否退出播放？",
        onCenterClick = {
          openDialog = false
          playerHost.pause()
          navController.pop()
        },
        onCancelClick = {
          openDialog = false
          if (wasPlaying) {
            playerHost.play()
          }
        },
      )
    }
  }
}
