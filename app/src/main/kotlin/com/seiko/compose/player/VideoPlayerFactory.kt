package com.seiko.compose.player

import android.content.Context
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.datasource.DefaultDataSource

interface VideoPlayerFactory {
  fun createPlayer(context: Context, source: VideoPlayerSource): Player

  companion object : VideoPlayerFactory {
    override fun createPlayer(context: Context, source: VideoPlayerSource): Player {
      return ExoPlayer.Builder(context)
        .build()
        .apply {
          val dataSourceFactory = DefaultDataSource.Factory(context)

          val mediaSource = when {
            source is VideoPlayerSource.Network && source.url.endsWith("m3u8") -> {
              HlsMediaSource.Factory(dataSourceFactory)
                .createMediaSource(source.toMediaItem())
            }
            else -> {
              ProgressiveMediaSource.Factory(dataSourceFactory)
                .createMediaSource(source.toMediaItem())
            }
          }

          setMediaSource(mediaSource)
          prepare()
        }
    }
  }
}
