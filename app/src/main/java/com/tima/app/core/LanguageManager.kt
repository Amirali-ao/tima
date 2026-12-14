package com.tima.app.core

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.tima.app.domain.model.AppLanguage
import java.util.Locale

/**
 * Per-app language support. AppCompat persists the choice, applies it on Android 13+ through the
 * system API and recreates the activity so the layout direction (RTL for Persian) flips.
 */
object LanguageManager {

    fun current(): AppLanguage {
        val locales = AppCompatDelegate.getApplicationLocales()
        val language = if (locales.isEmpty) Locale.getDefault().language else locales[0]?.language
        return if (language == "fa") AppLanguage.PERSIAN else AppLanguage.ENGLISH
    }

    fun apply(language: AppLanguage) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))
    }
}
