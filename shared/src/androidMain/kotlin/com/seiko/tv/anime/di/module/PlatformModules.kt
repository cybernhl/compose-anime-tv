package com.seiko.tv.anime.di.module

import androidx.room.Room
import androidx.room.RoomDatabase
import com.seiko.tv.anime.data.local.db.AnimeDataBase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun createHttpClientEngine(): HttpClientEngine = CIO.create()

actual val platformDbModule: Module = module {
    single<RoomDatabase.Builder<AnimeDataBase>> {
        // Keep the original database file name so existing favorites survive.
        Room.databaseBuilder(androidContext(), AnimeDataBase::class.java, "app-anime-db")
    }
}
