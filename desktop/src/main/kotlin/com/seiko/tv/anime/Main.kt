package com.seiko.tv.anime

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() {
    application {
        val windowState = rememberWindowState(width = 900.dp, height = 700.dp)
        Window(
            title = "ComposeAnimeYV",
            onCloseRequest = {
                exitApplication()
            },
        ) {
            UIShow()
        }
    }
}
