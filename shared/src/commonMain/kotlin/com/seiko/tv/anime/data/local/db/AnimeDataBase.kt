package com.seiko.tv.anime.data.local.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import com.seiko.tv.anime.data.local.db.converter.StringListConverter
import com.seiko.tv.anime.data.local.db.dao.AnimeDao
import com.seiko.tv.anime.data.local.db.model.DbAnime

@Database(
  entities = [
    DbAnime::class
  ],
  version = 1
)
@TypeConverters(
  StringListConverter::class
)
@ConstructedBy(AnimeDataBaseConstructor::class)
abstract class AnimeDataBase : RoomDatabase() {
  abstract fun animeDao(): AnimeDao
}

expect object AnimeDataBaseConstructor : RoomDatabaseConstructor<AnimeDataBase> {
  override fun initialize(): AnimeDataBase
}
