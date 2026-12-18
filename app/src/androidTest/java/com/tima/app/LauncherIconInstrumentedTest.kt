package com.tima.app

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tima.app.platform.LauncherIconController
import com.tima.app.domain.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LauncherIconInstrumentedTest {
    @Test
    fun seasonalThemesSwitchAliasesAndRestoreDefault() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val packageManager = context.packageManager
        val classPackage = MainActivity::class.java.packageName
        val defaultAlias = ComponentName(context.packageName, "$classPackage.DefaultLauncher")
        val christmasAlias = ComponentName(context.packageName, "$classPackage.ChristmasLauncher")
        val sakuraAlias = ComponentName(context.packageName, "$classPackage.SakuraLauncher")

        try {
            LauncherIconController.apply(context, ThemeMode.CHRISTMAS)
            assertEquals(
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                packageManager.getComponentEnabledSetting(christmasAlias),
            )
            assertEquals(
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                packageManager.getComponentEnabledSetting(defaultAlias),
            )

            LauncherIconController.apply(context, ThemeMode.SAKURA)
            assertEquals(
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                packageManager.getComponentEnabledSetting(sakuraAlias),
            )
            assertEquals(
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                packageManager.getComponentEnabledSetting(christmasAlias),
            )
            LauncherIconController.apply(context, ThemeMode.SYSTEM)
            assertEquals(
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                packageManager.getComponentEnabledSetting(defaultAlias),
            )
            assertEquals(
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                packageManager.getComponentEnabledSetting(sakuraAlias),
            )
            LauncherIconController.apply(context, ThemeMode.SYSTEM)
            assertEquals(
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                packageManager.getComponentEnabledSetting(defaultAlias),
            )
            assertEquals(
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                packageManager.getComponentEnabledSetting(christmasAlias),
            )
        } finally {
            LauncherIconController.apply(context, christmas = false)
        }
    }
}
