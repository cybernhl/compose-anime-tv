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
  primaryContainer = Color(0xFF3700B3),
  onPrimaryContainer = Color.White,
  secondary = Color(0xFF03DAC6),
  background = Color(0xFF121212),
  surface = Color(0xFF242424),
  surfaceVariant = Color(0xFF383838),
  error = Color(0xFFCF6679),
  onPrimary = Color.Black,
  onSecondary = Color.Black,
  onBackground = Color.White,
  onSurface = Color.White,
  onSurfaceVariant = Color(0xFFE0E0E0),
  onError = Color.Black,
)

private val LightColorPalette = lightColorScheme(
  primary = Color(0xFF6200EE),
  primaryContainer = Color(0xFFBB86FC),
  onPrimaryContainer = Color.Black,
  secondary = Color(0xFF03DAC6),
  background = backgroundColor,
  surface = Color.White,
  surfaceVariant = Color(0xFFE0E0E0),
  error = Color(0xFFB00020),
  onPrimary = Color.White,
  onSecondary = Color.Black,
  onBackground = textColor,
  onSurface = textColor,
  onSurfaceVariant = Color(0xFF444444),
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
