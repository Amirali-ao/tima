package com.tima.app.platform

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/** Keeps one stable TIMA launcher entry and icon. */
object LauncherIconController {
    private const val DEFAULT_ALIAS = ".DefaultLauncher"

    fun apply(context: Context) {
        val component = ComponentName(context.packageName, context.packageName + DEFAULT_ALIAS)
        context.packageManager.setComponentEnabledSetting(
            component,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
        )
    }
}
