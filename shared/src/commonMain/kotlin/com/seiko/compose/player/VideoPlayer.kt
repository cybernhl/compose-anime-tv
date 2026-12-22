package com.seiko.compose.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.seiko.compose.player.internal.DefaultVideoPlayerController
import com.seiko.compose.player.ui.MediaControlKeyEvent
import com.seiko.compose.player.ui.MediaControlLayout

internal val LocalVideoPlayerController =
  compositionLocalOf<VideoPlayerController> { error("VideoPlayerController is not initialized") }

private val VideoPlayerStateSaver = listSaver<VideoPlayerState, Any>(
  save = {
    listOf(
      it.isPlaying, it.controlsVisible, it.controlsEnabled,
      it.duration, it.currentPosition, it.bufferedPosition,
      it.videoSize.first, it.videoSize.second,
      it.playbackState.name, it.seekDirection.name,
    )
  },
  restore = {
    VideoPlayerState(
      isPlaying = it[0] as Boolean,
      controlsVisible = it[1] as Boolean,
      controlsEnabled = it[2] as Boolean,
      duration = it[3] as Long,
      currentPosition = it[4] as Long,
      bufferedPosition = it[5] as Long,
      videoSize = (it[6] as Int) to (it[7] as Int),
      playbackState = PlaybackState.valueOf(it[8] as String),
      seekDirection = VideoSeekDirection.valueOf(it[9] as String),
    )
  }
)

@Composable
fun rememberVideoPlayerController(player: PlatformPlayer): VideoPlayerController {
  val coroutineScope = rememberCoroutineScope()
  val controller = rememberSaveable(
    player, coroutineScope,
    saver = listSaver<DefaultVideoPlayerController, Any>(
      save = { controller ->
        val state = controller.currentState
        listOf<Any>(
          state.isPlaying, state.controlsVisible, state.controlsEnabled,
          state.duration, state.currentPosition, state.bufferedPosition,
          state.videoSize.first, state.videoSize.second,
          state.playbackState.name, state.seekDirection.name,
        )
      },
      restore = { values ->
        DefaultVideoPlayerController(
          player = player,
          initialState = VideoPlayerStateSaver.restore(values) ?: VideoPlayerState(),
          coroutineScope = coroutineScope
        )
      }
    ),
    init = {
      DefaultVideoPlayerController(
        player = player,
        initialState = VideoPlayerState(),
        coroutineScope = coroutineScope
      )
    }
  )
  DisposableEffect(player) {
    onDispose { player.release() }
  }
  return controller
}

@Composable
fun TvVideoPlayer(
  source: VideoPlayerSource,
  modifier: Modifier = Modifier,
) {
  val player = rememberPlatformPlayer(source)
  val controller = rememberVideoPlayerController(player)
  TvVideoPlayer(
    player = player,
    controller = controller,
    modifier = modifier,
  )
}

@Composable
fun TvVideoPlayer(
  player: PlatformPlayer,
  controller: VideoPlayerController,
  modifier: Modifier = Modifier,
) {
  CompositionLocalProvider(
    LocalVideoPlayerController provides controller
  ) {
    Box(modifier = modifier.background(Color.Black)) {
      PlatformPlayerSurface(player, modifier = Modifier.matchParentSize())
      MediaControlLayout(modifier = Modifier.matchParentSize())
      MediaControlKeyEvent(modifier = Modifier.matchParentSize())
    }
  }
}
