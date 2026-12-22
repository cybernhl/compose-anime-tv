package com.seiko.tv.anime.di.module

import co.touchlab.kermit.Logger
import com.seiko.tv.anime.YHDM_BAS_URL
import com.seiko.tv.anime.data.service.SakuraService
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import org.koin.dsl.module
import io.ktor.client.plugins.logging.Logger as KtorLogger

expect fun createHttpClientEngine(): HttpClientEngine

val httpModule = module {
    single {
        SakuraService(YHDM_BAS_URL, createHttpClient())
    }
}

private fun createHttpClient(): HttpClient {
    return HttpClient(createHttpClientEngine()) {
        install(HttpTimeout) {
            requestTimeoutMillis = 15000L
            connectTimeoutMillis = 15000L
            socketTimeoutMillis = 15000L
        }
        install(Logging) {
            level = LogLevel.INFO
            logger = object : KtorLogger {
                override fun log(message: String) {
                    Logger.withTag("Ktor").i { message }
                }
            }
        }
    }
}
