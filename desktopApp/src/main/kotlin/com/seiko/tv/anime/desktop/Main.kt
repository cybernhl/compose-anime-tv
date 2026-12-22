package com.seiko.tv.anime.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import coil3.ImageLoader
import coil3.SingletonImageLoader
import com.seiko.tv.anime.AnimeTvAppContent
import com.seiko.tv.anime.di.initKoin
import org.koin.core.context.GlobalContext

fun main() {
    initKoin()
    SingletonImageLoader.setSafe {
        GlobalContext.get().get<ImageLoader>()
    }
    application {
        val windowState = rememberWindowState()
        Window(
            onCloseRequest = ::exitApplication,
            state = windowState,
            title = "Compose Anime TV",
        ) {
            AnimeTvAppContent(onExitRequest = ::exitApplication)
        }
    }
}
