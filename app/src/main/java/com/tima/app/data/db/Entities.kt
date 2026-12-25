package com.tima.app.data.db

import androidx.room.Embedded
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.tima.app.domain.model.Priority

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Display name for custom categories; ignored for defaults, which use [defaultKey]. */
    val name: String,
    /** Non-null for the nine built-in categories (localised name comes from resources). */
    val defaultKey: String? = null,
    val colorArgb: Int,
    val sortOrder: Int = 0,
)

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("dateEpochDay"), Index("categoryId"), Index("isCompleted")],
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val notes: String = "",
    val dateEpochDay: Long,
    /** Minutes after midnight; null = no specific time. */
    val startMinute: Int? = null,
    val endMinute: Int? = null,
    val priority: Int = Priority.MEDIUM.value,
    val categoryId: Long? = null,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val createdAt: Long,
    val updatedAt: Long,
)

/** One reminder of a task. [minutesBefore] > 0 before the start, 0 at the start, < 0 after it. */
@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(entity = TaskEntity::class, parentColumns = ["id"], childColumns = ["taskId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("taskId")],
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val minutesBefore: Int,
    val enabled: Boolean = true,
)

/**
 * Alarm configuration. A task alarm has [taskId] set; stand-alone alarms (Stage 4) leave it null.
 * [repeatMask]: bit 0 = Monday ... bit 6 = Sunday; 0 = does not repeat.
 */
@Entity(
    tableName = "alarms",
    foreignKeys = [
        ForeignKey(entity = TaskEntity::class, parentColumns = ["id"], childColumns = ["taskId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("taskId")],
)
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long? = null,
    val label: String = "",
    val hour: Int,
    val minute: Int,
    val dateEpochDay: Long? = null,
    val repeatMask: Int = 0,
    val enabled: Boolean = true,
    val soundId: String = "classic",
    val vibrate: Boolean = true,
    val snoozeMinutes: Int = 10,
    val volumePercent: Int = 100,
    val createdAt: Long,
)

/** Planner entry: 0 = event, 1 = note, 2 = plan. */
@Entity(tableName = "events", indices = [Index("dateEpochDay")])
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String = "",
    val dateEpochDay: Long,
    val endDateEpochDay: Long? = null,
    val startMinute: Int? = null,
    val endMinute: Int? = null,
    /** 0 event, 1 note, 2 plan */
    val kind: Int = 0,
    @ColumnInfo(defaultValue = "0") val repeatsMonthly: Boolean = false,
    @ColumnInfo(defaultValue = "0") val repeatsYearly: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
)

data class TaskWithDetails(
    @Embedded val task: TaskEntity,
    @Relation(parentColumn = "categoryId", entityColumn = "id") val category: CategoryEntity?,
    @Relation(parentColumn = "id", entityColumn = "taskId") val reminders: List<ReminderEntity>,
    @Relation(parentColumn = "id", entityColumn = "taskId") val alarms: List<AlarmEntity>,
) {
    val priority: Priority get() = Priority.fromValue(task.priority)
}

data class AlarmWithTask(
    @Embedded val alarm: AlarmEntity,
    @Relation(parentColumn = "taskId", entityColumn = "id") val task: TaskEntity?,
)

data class CategoryCount(val categoryId: Long?, val count: Int)
