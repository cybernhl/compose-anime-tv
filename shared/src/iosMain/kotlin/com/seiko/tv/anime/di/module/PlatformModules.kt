package com.seiko.tv.anime.di.module

import androidx.room.Room
import androidx.room.RoomDatabase
import com.seiko.tv.anime.data.local.db.AnimeDataBase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSHomeDirectory

actual fun createHttpClientEngine(): HttpClientEngine = Darwin.create()

actual val platformDbModule: Module = module {
    single<RoomDatabase.Builder<AnimeDataBase>> {
        Room.databaseBuilder<AnimeDataBase>(
            name = NSHomeDirectory() + "/Documents/app-anime-db"
        )
    }
}
