package com.seiko.tv.anime.di.module

import androidx.room.Room
import androidx.room.RoomDatabase
import com.seiko.tv.anime.data.local.db.AnimeDataBase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO
import java.io.File
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun createHttpClientEngine(): HttpClientEngine = CIO.create()

actual val platformDbModule: Module = module {
    single<RoomDatabase.Builder<AnimeDataBase>> {
        val dbFile = File(System.getProperty("user.home"), ".compose-anime-tv/app-anime-db")
        dbFile.parentFile?.mkdirs()
        Room.databaseBuilder<AnimeDataBase>(name = dbFile.absolutePath)
    }
}
