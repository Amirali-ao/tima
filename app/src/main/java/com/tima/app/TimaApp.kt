package com.tima.app

import android.app.Application
import com.tima.app.data.db.TimaDatabase
import com.tima.app.data.repository.TaskRepository
import com.tima.app.data.repository.EventRepository
import com.tima.app.data.repository.AlarmRepository
import com.tima.app.data.repository.ProductivityRepository
import com.tima.app.data.repository.PlanLineRepository
import com.tima.app.platform.AlarmScheduler
import com.tima.app.platform.ReminderScheduler
import com.tima.app.data.settings.SettingsRepository

class TimaApp : Application() {
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
    val database: TimaDatabase by lazy { TimaDatabase.build(this) }
    val reminderScheduler: ReminderScheduler by lazy { ReminderScheduler(this) }
    val taskRepository: TaskRepository by lazy { TaskRepository(database, reminderScheduler) }
    val eventRepository: EventRepository by lazy { EventRepository(database, reminderScheduler) }
    val alarmScheduler: AlarmScheduler by lazy { AlarmScheduler(this) }
    val alarmRepository: AlarmRepository by lazy { AlarmRepository(database, alarmScheduler) }
    val productivityRepository: ProductivityRepository by lazy { ProductivityRepository(database) }
    val planLineRepository: PlanLineRepository by lazy { PlanLineRepository(database) }
}
