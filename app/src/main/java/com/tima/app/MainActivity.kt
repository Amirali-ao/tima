package com.tima.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tima.app.domain.model.ThemeMode
import com.tima.app.ui.TimaRoot
import com.tima.app.ui.settings.SettingsViewModel
import com.tima.app.ui.theme.TimaBlue
import com.tima.app.ui.theme.TimaTheme

/** AppCompatActivity is required for per-app language switching on all supported Android versions. */
class MainActivity : AppCompatActivity() {

    private val settingsViewModel: SettingsViewModel by viewModels { SettingsViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            TimaTheme(themeMode = settings?.themeMode ?: ThemeMode.SYSTEM) {
                val loaded = settings
                if (loaded != null) {
                    TimaRoot(loaded, settingsViewModel)
                } else {
                    // Brand-blue frame while DataStore loads: matches the splash, so there is no flash.
                    Box(Modifier.fillMaxSize().background(TimaBlue.Primary))
                }
            }
        }
    }
}
