package com.tima.app

import android.app.Application
import com.tima.app.data.settings.SettingsRepository

class TimaApp : Application() {
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
}
