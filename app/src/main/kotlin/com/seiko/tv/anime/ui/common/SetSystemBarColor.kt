package com.seiko.tv.anime.ui.common

import android.app.Activity
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * 配置状态栏
 */
@Composable
fun SetSystemBarColor(
  color: Color = Color.Transparent,
  useDarkIcons: Boolean = MaterialTheme.colors.isLight
) {
  val view = LocalView.current
  SideEffect {
    val window = (view.context as? Activity)?.window ?: return@SideEffect
    @Suppress("DEPRECATION")
    window.statusBarColor = color.toArgb()
    @Suppress("DEPRECATION")
    window.navigationBarColor = color.toArgb()
    WindowCompat.getInsetsController(window, view).apply {
      isAppearanceLightStatusBars = useDarkIcons
      isAppearanceLightNavigationBars = useDarkIcons
    }
  }
}
