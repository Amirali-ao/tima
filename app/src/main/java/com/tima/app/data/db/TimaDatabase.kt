package com.tima.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [CategoryEntity::class, TaskEntity::class, ReminderEntity::class, AlarmEntity::class, EventEntity::class, PlanWorkspaceEntity::class, PlanNodeEntity::class],
    version = 3,
    exportSchema = true,
)
abstract class TimaDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun taskDao(): TaskDao
    abstract fun reminderDao(): ReminderDao
    abstract fun alarmDao(): AlarmDao
    abstract fun eventDao(): EventDao
    abstract fun planWorkspaceDao(): PlanWorkspaceDao
    abstract fun planNodeDao(): PlanNodeDao

    companion object {
        const val NAME = "tima.db"
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE events ADD COLUMN repeatsMonthly INTEGER NOT NULL DEFAULT 0")
            }
        }
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS plan_workspaces (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL)")
                database.execSQL("CREATE TABLE IF NOT EXISTS plan_nodes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, workspaceId INTEGER NOT NULL, parentId INTEGER, title TEXT NOT NULL, isCompleted INTEGER NOT NULL, isRoot INTEGER NOT NULL, sortOrder INTEGER NOT NULL, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL, FOREIGN KEY(workspaceId) REFERENCES plan_workspaces(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(parentId) REFERENCES plan_nodes(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_plan_nodes_workspaceId ON plan_nodes(workspaceId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_plan_nodes_parentId ON plan_nodes(parentId)")
            }
        }

        fun build(context: Context): TimaDatabase =
            Room.databaseBuilder(context.applicationContext, TimaDatabase::class.java, NAME)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
    }
}
