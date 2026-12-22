package com.seiko.compose.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import idv.neo.ffmpeg.media.player.core.JavaCvPlayer
import idv.neo.ffmpeg.media.player.core.audio.JvmAudioSink
import idv.neo.ffmpeg.media.player.core.video.VideoSink
import idv.neo.ffmpeg.media.player.core.video.skia.SkiaVideoSink
import idv.neo.ffmpeg.media.player.ui.compose.VideoPlayerCanvas

/**
 * Desktop player backed by the user's JavaCvPlayer FFmpeg engine
 * (Skia video sink + JVM audio sink), behind the shared PlatformPlayer API.
 */
private class JavaCvPlatformPlayer(
  val javaCvPlayer: JavaCvPlayer,
) : PlatformPlayer {

  private var listener: PlatformPlayerListener? = null

  private val media3Listener = object : Player.Listener {
    override fun onPlaybackStateChanged(playbackState: Int) {
      listener?.onPlaybackStateChanged(
        when (playbackState) {
          Player.STATE_BUFFERING -> PlaybackState.BUFFERING
          Player.STATE_READY -> PlaybackState.READY
          Player.STATE_ENDED -> PlaybackState.ENDED
          else -> PlaybackState.IDLE
        }
      )
    }

    override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
      listener?.onPlayWhenReadyChanged(playWhenReady)
    }

    override fun onVideoSizeChanged(videoSize: VideoSize) {
      listener?.onVideoSizeChanged(videoSize.width, videoSize.height)
    }
  }

  init {
    javaCvPlayer.addListener(media3Listener)
  }

  override var playWhenReady: Boolean
    get() = javaCvPlayer.playWhenReady
    set(value) {
      javaCvPlayer.playWhenReady = value
    }

  override val isPlaying: Boolean get() = javaCvPlayer.isPlaying
  override val currentPosition: Long get() = javaCvPlayer.currentPosition
  override val duration: Long get() = javaCvPlayer.duration
  override val bufferedPosition: Long get() = javaCvPlayer.bufferedPosition

  override fun setListener(listener: PlatformPlayerListener?) {
    this.listener = listener
  }

  override fun seekTo(positionMs: Long) = javaCvPlayer.seekTo(positionMs)
  override fun stop() = javaCvPlayer.stop()

  override fun release() {
    javaCvPlayer.removeListener(media3Listener)
    javaCvPlayer.release()
  }
}

@Composable
actual fun rememberPlatformPlayer(source: VideoPlayerSource): PlatformPlayer {
  return remember(source) {
    val ffmpegOptions = buildMap {
      if (source is VideoPlayerSource.Network && source.headers.isNotEmpty()) {
        put(
          "headers",
          source.headers.entries.joinToString(separator = "\r\n", postfix = "\r\n") {
            "${it.key}: ${it.value}"
          }
        )
      }
    }
    val player = JavaCvPlayer.Builder()
      .setVideoSink(SkiaVideoSink())
      .setAudioSink(JvmAudioSink())
      .setFFmpegOptions(ffmpegOptions)
      .build()
    val url = when (source) {
      is VideoPlayerSource.Network -> source.url
      is VideoPlayerSource.Raw -> ""
    }
    if (url.isNotBlank()) {
      player.setMediaItem(MediaItem.Builder().setUri(url).build())
      player.prepare()
    }
    JavaCvPlatformPlayer(player)
  }
}

@Composable
actual fun PlatformPlayerSurface(player: PlatformPlayer, modifier: Modifier) {
  val javaCvPlayer = (player as? JavaCvPlatformPlayer)?.javaCvPlayer ?: return
  VideoPlayerCanvas(
    player = javaCvPlayer,
    modifier = modifier,
    renderMode = VideoSink.RenderMode.SKIA,
    contentScale = ContentScale.Fit
  )
}
