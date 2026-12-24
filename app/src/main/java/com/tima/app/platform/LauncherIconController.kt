package com.tima.app.platform

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.tima.app.MainActivity
import com.tima.app.domain.model.ThemeMode

/** Keeps the original launcher entry point stable for every appearance mode. */
object LauncherIconController {
    private const val DEFAULT_ALIAS = ".DefaultLauncher"
    private const val CHRISTMAS_ALIAS = ".ChristmasLauncher"
    private const val SAKURA_ALIAS = ".SakuraLauncher"

    fun apply(context: Context, @Suppress("UNUSED_PARAMETER") themeMode: ThemeMode) {
        val packageManager = context.packageManager
        fun component(alias: String) = ComponentName(
            context.packageName,
            MainActivity::class.java.packageName + alias,
        )
        // Old aliases remain in the manifest for installed-app compatibility,
        // but new app launches always use the standard TIMA icon.
        val aliases = listOf(DEFAULT_ALIAS, CHRISTMAS_ALIAS, SAKURA_ALIAS)
        packageManager.setComponentEnabledSetting(
            component(DEFAULT_ALIAS),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
        )
        aliases.filterNot { it == DEFAULT_ALIAS }.forEach { alias ->
            packageManager.setComponentEnabledSetting(
                component(alias),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        }
    }
}
