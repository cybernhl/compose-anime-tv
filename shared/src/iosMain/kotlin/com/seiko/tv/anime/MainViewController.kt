package com.seiko.tv.anime

import androidx.compose.ui.window.ComposeUIViewController
import com.seiko.tv.anime.di.initShared
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    initShared()
    return ComposeUIViewController { AnimeTvAppContent() }
}
