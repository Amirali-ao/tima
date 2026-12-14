package com.tima.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CategoryEntity::class, TaskEntity::class, ReminderEntity::class, AlarmEntity::class, EventEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class TimaDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun taskDao(): TaskDao
    abstract fun reminderDao(): ReminderDao
    abstract fun alarmDao(): AlarmDao
    abstract fun eventDao(): EventDao

    companion object {
        const val NAME = "tima.db"

        fun build(context: Context): TimaDatabase =
            Room.databaseBuilder(context.applicationContext, TimaDatabase::class.java, NAME).build()
    }
}
