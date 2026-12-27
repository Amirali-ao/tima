package com.tima.app.platform

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/** Keeps one stable TIMA launcher entry and icon. */
object LauncherIconController {
    private const val DEFAULT_ALIAS_CLASS = "com.tima.app.DefaultLauncher"

    fun apply(context: Context) {
        val component = ComponentName(context.packageName, DEFAULT_ALIAS_CLASS)
        context.packageManager.setComponentEnabledSetting(
            component,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
        )
    }
}
