package com.seiko.tv.anime.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.seiko.tv.anime.AnimeTvAppContent
import com.seiko.tv.anime.di.initShared

fun main() {
    initShared()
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
