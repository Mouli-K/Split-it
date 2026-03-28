package com.mouli.splitit.data

import android.content.Context
import android.content.SharedPreferences
import com.mouli.splitit.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ThemePreferences(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences("split_it_theme_preferences", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(readThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(themeMode: ThemeMode) {
        preferences.edit().putString(KEY_THEME_MODE, themeMode.name).apply()
        _themeMode.value = themeMode
    }

    private fun readThemeMode(): ThemeMode =
        preferences.getString(KEY_THEME_MODE, null)
            ?.let { stored -> ThemeMode.entries.firstOrNull { it.name == stored } }
            ?: ThemeMode.DARK

    private companion object {
        const val KEY_THEME_MODE = "theme_mode"
    }
}
