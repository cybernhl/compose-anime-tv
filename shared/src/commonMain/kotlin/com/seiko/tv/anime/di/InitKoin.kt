package com.seiko.tv.anime.di

import com.seiko.tv.anime.di.module.imageLoaderModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(appDeclaration: KoinAppDeclaration = {}): KoinApplication {
    return startKoin {
        appDeclaration()
        modules(sharedModules + imageLoaderModule + platformModule)
    }
}
