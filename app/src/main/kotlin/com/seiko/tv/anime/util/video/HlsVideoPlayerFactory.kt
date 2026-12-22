package com.seiko.tv.anime.util.video

import android.content.Context
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.datasource.DefaultDataSource
import com.seiko.compose.player.VideoPlayerFactory
import com.seiko.compose.player.VideoPlayerSource
import com.seiko.compose.player.toMediaItem

object HlsVideoPlayerFactory : VideoPlayerFactory {
  override fun createPlayer(context: Context, source: VideoPlayerSource): Player {
    return ExoPlayer.Builder(context)
      .build()
      .apply {
        val dataSourceFactory = DefaultDataSource.Factory(context)

        val mediaSource = if (source is VideoPlayerSource.Network && source.url.endsWith("m3u8")) {
          HlsMediaSource.Factory(dataSourceFactory)
            .createMediaSource(source.toMediaItem())
        } else {
          ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(source.toMediaItem())
        }

        setMediaSource(mediaSource)
        prepare()
      }
  }
}
