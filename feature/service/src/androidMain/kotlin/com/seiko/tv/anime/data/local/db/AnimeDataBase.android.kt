package com.seiko.tv.anime.data.local.db

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

fun getDatabaseBuilder(ctx: Context): RoomDatabase.Builder<AnimeDataBase> {
    val appContext = ctx.applicationContext
    val dbFile = appContext.getDatabasePath(DbName)
    return Room.databaseBuilder<AnimeDataBase>(
        context = appContext,
        name = dbFile.absolutePath
    )
}