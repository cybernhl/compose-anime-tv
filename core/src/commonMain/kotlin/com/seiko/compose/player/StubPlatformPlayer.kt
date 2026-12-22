package com.seiko.compose.player

/**
 * No-op player used until a real engine is integrated per platform
 * (Desktop: JavaCvPlayer in stage 6; iOS: AVPlayer).
 */
class StubPlatformPlayer : PlatformPlayer {
  override var playWhenReady: Boolean = false
  override val isPlaying: Boolean = false
  override val currentPosition: Long = 0L
  override val duration: Long = 0L
  override val bufferedPosition: Long = 0L
  override fun setListener(listener: PlatformPlayerListener?) = Unit
  override fun seekTo(positionMs: Long) = Unit
  override fun stop() = Unit
  override fun release() = Unit
}
