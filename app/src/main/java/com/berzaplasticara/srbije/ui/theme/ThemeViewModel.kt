package com.berzaplasticara.srbije.ui.theme

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ThemeViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("app_theme_prefs", Context.MODE_PRIVATE)

    private val _isDarkTheme = MutableStateFlow<Boolean?>(loadSavedTheme())
    val isDarkTheme: StateFlow<Boolean?> = _isDarkTheme.asStateFlow()

    private fun loadSavedTheme(): Boolean? {
        return if (prefs.contains("is_dark_mode")) {
            prefs.getBoolean("is_dark_mode", false)
        } else {
            null // prati sistemska podešavanja
        }
    }

    fun toggleDarkTheme(currentIsDark: Boolean) {
        val nextState = !currentIsDark
        _isDarkTheme.value = nextState
        prefs.edit().putBoolean("is_dark_mode", nextState).apply()
    }
}
