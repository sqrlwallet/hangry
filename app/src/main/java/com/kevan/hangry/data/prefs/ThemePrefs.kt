package com.kevan.hangry.data.prefs

import android.content.Context
import androidx.compose.runtime.mutableStateOf

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT
}

/**
 * The overall look of the app. [CLASSIC] follows [ThemeMode]; the others each have a fixed light or
 * dark appearance of their own.
 */
enum class AppStyle {
    CLASSIC,
    STICKER,
    GRAPHITE,
    HEALTH,
    VOLT;

    /** Null when the style follows the light/dark choice. */
    val fixedDark: Boolean?
        get() = when (this) {
            CLASSIC -> null
            STICKER, HEALTH -> false
            GRAPHITE, VOLT -> true
        }
}

/**
 * App theme preferences: System default, Dark (Obsidian), or Light (Cream).
 * Uses snapshot state so changing the theme updates the entire UI instantly.
 */
object ThemePrefs {
    private const val FILE = "hangry_theme"
    private const val KEY_THEME_MODE = "theme_mode"

    private const val KEY_STYLE = "app_style"

    private val themeModeState = mutableStateOf<ThemeMode?>(null)
    private val styleState = mutableStateOf<AppStyle?>(null)

    private fun prefs(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun themeMode(context: Context): ThemeMode = themeModeState.value ?: run {
        val stored = prefs(context).getString(KEY_THEME_MODE, null)
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM
        themeModeState.value = stored
        stored
    }

    fun setThemeMode(context: Context, mode: ThemeMode) {
        prefs(context).edit().putString(KEY_THEME_MODE, mode.name).apply()
        themeModeState.value = mode
    }

    fun appStyle(context: Context): AppStyle = styleState.value ?: run {
        val stored = prefs(context).getString(KEY_STYLE, null)
            ?.let { runCatching { AppStyle.valueOf(it) }.getOrNull() } ?: AppStyle.CLASSIC
        styleState.value = stored
        stored
    }

    fun setAppStyle(context: Context, style: AppStyle) {
        prefs(context).edit().putString(KEY_STYLE, style.name).apply()
        styleState.value = style
    }
}
