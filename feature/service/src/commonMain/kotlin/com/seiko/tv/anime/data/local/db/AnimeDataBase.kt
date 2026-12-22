package com.seiko.tv.anime.data.local.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.seiko.tv.anime.data.local.db.converter.StringListConverter
import com.seiko.tv.anime.data.local.db.dao.AnimeDao
import com.seiko.tv.anime.data.local.db.model.DbAnime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

val DbName = "Anime.db"
@Database(
    entities = [
        DbAnime::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(
    StringListConverter::class
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AnimeDataBase : RoomDatabase() {
    companion object {
        @Volatile
        private var INSTANCE: AnimeDataBase? = null
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        fun getInstance(builder: RoomDatabase.Builder<AnimeDataBase>): AnimeDataBase {
            return builder
                .setDriver(BundledSQLiteDriver())
                .addCallback(object : Callback() {
                    override fun onCreate(connection: SQLiteConnection) {
                        super.onCreate(connection)

                    }

                    override fun onOpen(connection: SQLiteConnection) {
                        super.onOpen(connection)

                    }
                })
                .fallbackToDestructiveMigrationOnDowngrade(true)
                .setQueryCoroutineContext(Dispatchers.IO)
                .build().also {
                    INSTANCE = it
                }
        }
    }
    abstract fun animeDao(): AnimeDao
}

@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AnimeDataBase> {
    override fun initialize(): AnimeDataBase
}