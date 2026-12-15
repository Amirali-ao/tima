package com.tima.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [CategoryEntity::class, TaskEntity::class, ReminderEntity::class, AlarmEntity::class, EventEntity::class],
    version = 2,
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
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE events ADD COLUMN repeatsMonthly INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun build(context: Context): TimaDatabase =
            Room.databaseBuilder(context.applicationContext, TimaDatabase::class.java, NAME)
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
