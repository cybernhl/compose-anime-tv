package com.seiko.compose.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
actual fun rememberPlatformPlayer(source: VideoPlayerSource): PlatformPlayer {
  return remember(source) { StubPlatformPlayer() }
}

@Composable
actual fun PlatformPlayerSurface(player: PlatformPlayer, modifier: Modifier) {
  Box(modifier = modifier.background(Color.Black))
}
