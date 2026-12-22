package com.seiko.compose.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Playback states mirroring Media3's Player.STATE_* values. */
enum class PlaybackState {
  IDLE,
  BUFFERING,
  READY,
  ENDED,
}

interface PlatformPlayerListener {
  fun onPlaybackStateChanged(state: PlaybackState) {}
  fun onPlayWhenReadyChanged(playWhenReady: Boolean) {}
  fun onVideoSizeChanged(width: Int, height: Int) {}
}

/**
 * Platform playback engine behind the shared player UI.
 * Android: Media3 ExoPlayer. Desktop: JavaCvPlayer (stage 6).
 * iOS: AVPlayer (to be integrated).
 */
interface PlatformPlayer {
  var playWhenReady: Boolean
  val isPlaying: Boolean
  val currentPosition: Long
  val duration: Long
  val bufferedPosition: Long

  fun setListener(listener: PlatformPlayerListener?)
  fun seekTo(positionMs: Long)
  fun stop()
  fun release()
}

@Composable
expect fun rememberPlatformPlayer(source: VideoPlayerSource): PlatformPlayer

@Composable
expect fun PlatformPlayerSurface(player: PlatformPlayer, modifier: Modifier = Modifier)
