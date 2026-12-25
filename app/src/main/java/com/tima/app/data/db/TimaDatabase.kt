package com.tima.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [CategoryEntity::class, TaskEntity::class, ReminderEntity::class, AlarmEntity::class, EventEntity::class, PlanWorkspaceEntity::class, PlanNodeEntity::class],
    version = 4,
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
                ensureYearlyRecurrenceColumn(database)
            }
        }

        // Some v3 installs may already have this column, while v2 installs never received
        // a migration for it. Reconcile both safely without discarding any event rows.
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                ensureYearlyRecurrenceColumn(database)
            }
        }

        /**
         * Ensures Room's events schema contains repeatsYearly with the declared DEFAULT 0.
         * Rebuilds only the events table when needed and copies every existing event field.
         */
        private fun ensureYearlyRecurrenceColumn(database: SupportSQLiteDatabase) {
            var hasColumn = false
            var hasExpectedDefault = false
            database.query("PRAGMA table_info(events)").use { cursor ->
                val nameIndex = cursor.getColumnIndex("name")
                val defaultIndex = cursor.getColumnIndex("dflt_value")
                while (cursor.moveToNext()) {
                    if (cursor.getString(nameIndex) == "repeatsYearly") {
                        hasColumn = true
                        hasExpectedDefault = !cursor.isNull(defaultIndex) &&
                            cursor.getString(defaultIndex).trim('(', ')', '\'') == "0"
                        break
                    }
                }
            }
            if (hasColumn && hasExpectedDefault) return

            val yearlyValue = if (hasColumn) "repeatsYearly" else "0"
            database.execSQL(
                """
                CREATE TABLE events_migration_new (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    title TEXT NOT NULL,
                    notes TEXT NOT NULL,
                    dateEpochDay INTEGER NOT NULL,
                    endDateEpochDay INTEGER,
                    startMinute INTEGER,
                    endMinute INTEGER,
                    kind INTEGER NOT NULL,
                    repeatsMonthly INTEGER NOT NULL DEFAULT 0,
                    repeatsYearly INTEGER NOT NULL DEFAULT 0,
                    createdAt INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL
                )
                """.trimIndent(),
            )
            database.execSQL(
                """
                INSERT INTO events_migration_new (
                    id, title, notes, dateEpochDay, endDateEpochDay,
                    startMinute, endMinute, kind, repeatsMonthly, repeatsYearly,
                    createdAt, updatedAt
                )
                SELECT
                    id, title, notes, dateEpochDay, endDateEpochDay,
                    startMinute, endMinute, kind, repeatsMonthly, $yearlyValue,
                    createdAt, updatedAt
                FROM events
                """.trimIndent(),
            )
            database.execSQL("DROP TABLE events")
            database.execSQL("ALTER TABLE events_migration_new RENAME TO events")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_events_dateEpochDay ON events(dateEpochDay)")
        }

        fun build(context: Context): TimaDatabase =
            Room.databaseBuilder(context.applicationContext, TimaDatabase::class.java, NAME)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()
    }
}
