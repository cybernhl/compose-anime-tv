package com.seiko.tv.anime.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

// Color values carried over from the Material2 palettes (darkColors/lightColors
// defaults plus this app's background/surface overrides) so the Material3
// migration does not change the app's appearance.
private val DarkColorPalette = darkColorScheme(
  primary = Color(0xFFBB86FC),
  secondary = Color(0xFF03DAC6),
  background = Color(0xFF121212),
  surface = Color(0xFF121212),
  error = Color(0xFFCF6679),
  onPrimary = Color.Black,
  onSecondary = Color.Black,
  onBackground = Color.White,
  onSurface = Color.White,
  onError = Color.Black,
)

private val LightColorPalette = lightColorScheme(
  primary = Color(0xFF6200EE),
  secondary = Color(0xFF03DAC6),
  background = backgroundColor,
  surface = Color.White,
  error = Color(0xFFB00020),
  onPrimary = Color.White,
  onSecondary = Color.Black,
  onBackground = textColor,
  onSurface = textColor,
  onError = Color.White,
)

@Composable
fun AnimeTvTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) {
    DarkColorPalette
  } else {
    LightColorPalette
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = Shapes,
    content = {
      CompositionLocalProvider(
        LocalUiValue provides UiValue(),
        content = content
      )
    }
  )
}
