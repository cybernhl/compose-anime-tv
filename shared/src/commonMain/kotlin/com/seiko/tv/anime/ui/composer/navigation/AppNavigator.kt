package com.seiko.tv.anime.ui.composer.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions

interface AppNavigator {
  fun push(router: Router, isSingleTop: Boolean = false) = push(router.route, isSingleTop)

  fun push(route: String, isSingleTop: Boolean = false): Boolean

  fun pop(): Boolean

  val navController: NavHostController
}

class AppNavigatorImpl(override val navController: NavHostController) : AppNavigator {

  override fun push(route: String, isSingleTop: Boolean): Boolean {
    navController.navigate(
      route,
      navOptions {
        launchSingleTop = isSingleTop
      }
    )
    return true
  }

  override fun pop(): Boolean {
    if (navController.previousBackStackEntry != null) {
      return navController.popBackStack()
    }
    return false
  }
}

@Composable
fun rememberAppNavigator(): AppNavigator {
  val navController = rememberNavController()
  return remember(navController) { AppNavigatorImpl(navController) }
}
