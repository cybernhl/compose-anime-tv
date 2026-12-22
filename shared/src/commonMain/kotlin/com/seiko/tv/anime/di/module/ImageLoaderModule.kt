package com.seiko.tv.anime.di.module

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.memory.MemoryCache
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import coil3.util.DebugLogger
import org.koin.dsl.module

internal val imageLoaderModule = module {
    single {
        ImageLoader.Builder(get<PlatformContext>())
            .crossfade(true)
            .components {
                add(KtorNetworkFetcherFactory())
            }
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizeBytes(64L * 1024 * 1024)
                    .build()
            }
            .logger(DebugLogger())
            .build()
    }
}
