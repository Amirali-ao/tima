package com.tima.app.platform

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.tima.app.MainActivity

/** Switches between the existing launcher icon and the seasonal Christmas icon. */
object LauncherIconController {
    private const val DEFAULT_ALIAS = ".DefaultLauncher"
    private const val CHRISTMAS_ALIAS = ".ChristmasLauncher"

    fun apply(context: Context, christmas: Boolean) {
        val packageManager = context.packageManager
        val defaultComponent = ComponentName(context.packageName, MainActivity::class.java.packageName + DEFAULT_ALIAS)
        val christmasComponent = ComponentName(context.packageName, MainActivity::class.java.packageName + CHRISTMAS_ALIAS)

        // Enable the destination first so the launcher never temporarily has no entry point.
        if (christmas) {
            packageManager.setComponentEnabledSetting(
                christmasComponent,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
            packageManager.setComponentEnabledSetting(
                defaultComponent,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        } else {
            packageManager.setComponentEnabledSetting(
                defaultComponent,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
            packageManager.setComponentEnabledSetting(
                christmasComponent,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        }
    }
}
