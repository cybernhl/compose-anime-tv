package com.seiko.tv.anime.di.module

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.seiko.tv.anime.data.local.db.AnimeDataBase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.module.Module
import org.koin.dsl.module

/** Provides a platform-specific [RoomDatabase.Builder] for [AnimeDataBase]. */
expect val platformDbModule: Module

val dbModule = module {
    includes(platformDbModule)
    single {
        get<RoomDatabase.Builder<AnimeDataBase>>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
}
