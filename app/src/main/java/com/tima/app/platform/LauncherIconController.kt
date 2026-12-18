package com.tima.app.platform

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.tima.app.MainActivity
import com.tima.app.domain.model.ThemeMode

/** Switches launcher aliases to match the selected seasonal theme. */
object LauncherIconController {
    private const val DEFAULT_ALIAS = ".DefaultLauncher"
    private const val CHRISTMAS_ALIAS = ".ChristmasLauncher"
    private const val SAKURA_ALIAS = ".SakuraLauncher"

    fun apply(context: Context, themeMode: ThemeMode) {
        val packageManager = context.packageManager
        fun component(alias: String) = ComponentName(
            context.packageName,
            MainActivity::class.java.packageName + alias,
        )
        val selected = when (themeMode) {
            ThemeMode.CHRISTMAS -> CHRISTMAS_ALIAS
            ThemeMode.SAKURA -> SAKURA_ALIAS
            else -> DEFAULT_ALIAS
        }
        val aliases = listOf(DEFAULT_ALIAS, CHRISTMAS_ALIAS, SAKURA_ALIAS)
        // Enable the destination first so Android always has a launcher entry point.
        packageManager.setComponentEnabledSetting(
            component(selected),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
        )
        aliases.filterNot { it == selected }.forEach { alias ->
            packageManager.setComponentEnabledSetting(
                component(alias),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        }
    }
}
