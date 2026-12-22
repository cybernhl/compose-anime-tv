package com.seiko.compose.player

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.PlayerView

private class Media3PlatformPlayer(private val exoPlayer: ExoPlayer) : PlatformPlayer {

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
    exoPlayer.addListener(media3Listener)
  }

  override var playWhenReady: Boolean
    get() = exoPlayer.playWhenReady
    set(value) {
      exoPlayer.playWhenReady = value
    }

  override val isPlaying: Boolean get() = exoPlayer.isPlaying
  override val currentPosition: Long get() = exoPlayer.currentPosition
  override val duration: Long get() = exoPlayer.duration
  override val bufferedPosition: Long get() = exoPlayer.bufferedPosition

  override fun setListener(listener: PlatformPlayerListener?) {
    this.listener = listener
  }

  override fun seekTo(positionMs: Long) = exoPlayer.seekTo(positionMs)
  override fun stop() = exoPlayer.stop()

  override fun release() {
    exoPlayer.removeListener(media3Listener)
    exoPlayer.release()
  }

  fun attachTo(playerView: PlayerView) {
    playerView.player = exoPlayer
  }
}

@Composable
actual fun rememberPlatformPlayer(source: VideoPlayerSource): PlatformPlayer {
  val context = LocalContext.current
  return remember(source) {
    val httpFactory = DefaultHttpDataSource.Factory()
    if (source is VideoPlayerSource.Network && source.headers.isNotEmpty()) {
      httpFactory.setDefaultRequestProperties(source.headers)
    }
    val dataSourceFactory = DefaultDataSource.Factory(context, httpFactory)
    val mediaItem = when (source) {
      is VideoPlayerSource.Network -> MediaItem.fromUri(Uri.parse(source.url))
      is VideoPlayerSource.Raw ->
        MediaItem.fromUri(RawResourceDataSource.buildRawResourceUri(source.resId))
    }
    val mediaSource = if (source is VideoPlayerSource.Network &&
      source.url.substringBefore('?').endsWith(".m3u8")
    ) {
      HlsMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
    } else {
      ProgressiveMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
    }
    val exoPlayer = ExoPlayer.Builder(context).build().apply {
      setMediaSource(mediaSource)
      prepare()
    }
    Media3PlatformPlayer(exoPlayer)
  }
}

@Composable
actual fun PlatformPlayerSurface(player: PlatformPlayer, modifier: Modifier) {
  val controller = LocalVideoPlayerController.current
  val state by controller.state.collectAsState()
  val lifecycleOwner = LocalLifecycleOwner.current

  AndroidView(
    modifier = modifier,
    factory = { context ->
      PlayerView(context).apply {
        useController = false
        (player as? Media3PlatformPlayer)?.attachTo(this)
      }
    },
    update = { playerView ->
      (player as? Media3PlatformPlayer)?.attachTo(playerView)
    }
  )

  DisposableEffect(lifecycleOwner, player) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_START -> if (state.isPlaying) controller.play()
        Lifecycle.Event.ON_STOP -> controller.pause()
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }
}
