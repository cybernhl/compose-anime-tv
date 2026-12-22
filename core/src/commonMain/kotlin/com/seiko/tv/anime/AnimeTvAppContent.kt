package com.seiko.tv.anime

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.seiko.compose.focuskit.handleBack
import com.seiko.tv.anime.ui.composer.navigation.AppNavigator
import com.seiko.tv.anime.ui.composer.navigation.Router
import com.seiko.tv.anime.ui.composer.navigation.rememberAppNavigator
import com.seiko.tv.anime.ui.theme.AnimeTvTheme
import com.seiko.tv.anime.util.NoRippleIndication
import com.seiko.tv.anime.util.ToastScreenComponent

/**
 * Shared app entry for Android / iOS / Desktop.
 *
 * [onExitRequest] is invoked when back is pressed at the root destination
 * (Android: double-back-to-exit; Desktop: close window; iOS: no-op).
 */
@Composable
fun AnimeTvAppContent(
  onExitRequest: () -> Unit = {},
  onNavigatorReady: (AppNavigator) -> Unit = {},
) {
  val appNavigator = rememberAppNavigator()
  SideEffect { onNavigatorReady(appNavigator) }

  AnimeTvTheme {
    BoxWithConstraints(Modifier.fillMaxSize()) {
      // Design-size adaptation previously done with Android display metrics:
      // scale density so the shorter screen edge maps to 480dp.
      val baseDensity = LocalDensity.current
      val designEdge = if (maxWidth < maxHeight) maxWidth else maxHeight
      val scale = designEdge.value / 480f
      val scaledDensity = Density(
        density = baseDensity.density * scale,
        fontScale = baseDensity.fontScale * scale
      )
      CompositionLocalProvider(
        LocalAppNavigator provides appNavigator,
        LocalIndication provides NoRippleIndication,
        LocalDensity provides scaledDensity
      ) {
        Box(
          Modifier
            .fillMaxSize()
            .handleBack {
              if (!appNavigator.pop()) onExitRequest()
            }
        ) {
          Router(appNavigator)
          ToastScreenComponent()
        }
      }
    }
  }
}
