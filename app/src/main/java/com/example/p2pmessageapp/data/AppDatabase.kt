package com.example.p2pmessageapp.data

import androidx.room.Database
import androidx.room.RoomDatabase


@Database(
    entities = [MessageEntity::class, StatisticsEntity::class], // ★ここに追加
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
}