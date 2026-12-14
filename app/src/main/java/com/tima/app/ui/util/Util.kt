package com.tima.app.ui.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalConfiguration
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun currentLocale(): Locale = LocalConfiguration.current.locales[0]

fun formatNumber(locale: Locale, value: Int): String = NumberFormat.getInstance(locale).format(value)

fun formatPercent(locale: Locale, fraction: Float): String = NumberFormat.getPercentInstance(locale).format(fraction.toDouble())

/** Emits the current time, updating exactly on every minute boundary. */
@Composable
fun rememberMinuteClock(): State<Long> = produceState(initialValue = System.currentTimeMillis()) {
    while (true) {
        delay(60_000L - System.currentTimeMillis() % 60_000L)
        value = System.currentTimeMillis()
    }
}
