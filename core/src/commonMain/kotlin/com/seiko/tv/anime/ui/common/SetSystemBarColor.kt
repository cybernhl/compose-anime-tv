package com.seiko.tv.anime.ui.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** 配置状态栏（Android 实际生效，iOS/Desktop 為 no-op） */
@Composable
expect fun SetSystemBarColor(
  color: Color = Color.Transparent,
  useDarkIcons: Boolean = MaterialTheme.colorScheme.background.luminance() > 0.5f
)
