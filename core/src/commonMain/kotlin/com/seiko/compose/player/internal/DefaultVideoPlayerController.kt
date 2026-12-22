package com.seiko.compose.player.internal

import com.seiko.compose.player.PlatformPlayer
import com.seiko.compose.player.PlatformPlayerListener
import com.seiko.compose.player.PlaybackState
import com.seiko.compose.player.VideoPlayerAction
import com.seiko.compose.player.VideoPlayerController
import com.seiko.compose.player.VideoPlayerState
import com.seiko.compose.player.VideoSeekDirection
import com.seiko.compose.player.stateReducer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
internal class DefaultVideoPlayerController(
  private val player: PlatformPlayer,
  private val coroutineScope: CoroutineScope,
  initialState: VideoPlayerState,
) : VideoPlayerController {

  private val intents = Channel<VideoPlayerAction>(
    capacity = Channel.BUFFERED,
    onBufferOverflow = BufferOverflow.SUSPEND
  )

  @OptIn(ExperimentalCoroutinesApi::class)
  private val _state = intents.receiveAsFlow()
    .scan(initialState, ::stateReducer)
    .flowOn(Dispatchers.IO)
    .stateIn(coroutineScope, SharingStarted.Lazily, initialState)

  override val state: StateFlow<VideoPlayerState>
    get() = _state

  val currentState: VideoPlayerState
    get() = _state.value

  override val isPlaying: Boolean
    get() = player.playWhenReady

  private val playerListener = object : PlatformPlayerListener {

    override fun onPlaybackStateChanged(state: PlaybackState) {
      if (state == PlaybackState.READY) {
        seekFinish()
        updateProgress()
      }
      updatePlaybackState(state)
    }

    override fun onPlayWhenReadyChanged(playWhenReady: Boolean) {
      updatePlayState(playWhenReady)
    }

    override fun onVideoSizeChanged(width: Int, height: Int) {
      updateVideoSize(width, height)
    }
  }

  init {
    player.playWhenReady = initialState.isPlaying
    player.setListener(playerListener)
  }

  override fun play() {
    player.playWhenReady = true
  }

  override fun pause() {
    player.playWhenReady = false
  }

  override fun playToggle() {
    if (player.isPlaying) pause()
    else play()
  }

  override fun seekRewind() {
    val target = (player.currentPosition - 10_000).coerceAtLeast(0)
    player.seekTo(target)
    updateDurationAndPosition()
    updateSeekAction(VideoSeekDirection.Rewind)
  }

  override fun seekForward() {
    val target = (player.currentPosition + 10_000).coerceAtMost(player.duration)
    player.seekTo(target)
    updateDurationAndPosition()
    updateSeekAction(VideoSeekDirection.Forward)
  }

  override fun seekFinish() {
    updateSeekAction(VideoSeekDirection.NONE)
  }

  override fun seekTo(positionMs: Long) {
    player.seekTo(positionMs)
  }

  override fun reset() {
    player.stop()
  }

  override fun showControl() {
    intents.trySend(VideoPlayerAction.ControlsVisible(true))
  }

  override fun hideControl() {
    intents.trySend(VideoPlayerAction.ControlsVisible(false))
  }

  private var updateProgressJob: Job? = null
  private fun updateProgress() {
    updateProgressJob?.cancel()
    updateProgressJob = coroutineScope.launch {
      while (isActive) {
        updateDurationAndPosition()
        delay(250)
      }
    }
  }

  private fun updateDurationAndPosition() {
    intents.trySend(
      VideoPlayerAction.Progress(
        duration = player.duration.coerceAtLeast(0L),
        currentPosition = player.currentPosition.coerceAtLeast(0L),
        bufferedPosition = player.bufferedPosition.coerceAtLeast(0L),
      )
    )
  }

  private fun updatePlaybackState(playbackState: PlaybackState) {
    intents.trySend(VideoPlayerAction.PlaybackStateChanged(playbackState))
  }

  private fun updatePlayState(playWhenReady: Boolean) {
    intents.trySend(VideoPlayerAction.PlayState(playWhenReady))
  }

  private fun updateVideoSize(width: Int, height: Int) {
    intents.trySend(VideoPlayerAction.VideoSize(width to height))
  }

  private fun updateSeekAction(seekAction: VideoSeekDirection) {
    intents.trySend(VideoPlayerAction.SeekDirection(seekAction))
  }
}
