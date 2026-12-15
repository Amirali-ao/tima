package com.tima.app

import android.app.Application
import com.tima.app.data.db.TimaDatabase
import com.tima.app.data.repository.TaskRepository
import com.tima.app.data.repository.EventRepository
import com.tima.app.data.settings.SettingsRepository

class TimaApp : Application() {
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
    val database: TimaDatabase by lazy { TimaDatabase.build(this) }
    val taskRepository: TaskRepository by lazy { TaskRepository(database) }
    val eventRepository: EventRepository by lazy { EventRepository(database) }
}
