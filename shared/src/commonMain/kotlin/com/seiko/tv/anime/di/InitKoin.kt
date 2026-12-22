package com.seiko.tv.anime.di

import coil3.ImageLoader
import coil3.SingletonImageLoader
import com.seiko.tv.anime.di.module.imageLoaderModule
import org.koin.core.KoinApplication
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(appDeclaration: KoinAppDeclaration = {}): KoinApplication {
    return startKoin {
        appDeclaration()
        modules(sharedModules + imageLoaderModule + platformModule)
    }
}

/** DI + Coil singleton setup shared by iOS/Desktop entry points. */
fun initShared() {
    initKoin()
    SingletonImageLoader.setSafe {
        GlobalContext.get().get<ImageLoader>()
    }
}
