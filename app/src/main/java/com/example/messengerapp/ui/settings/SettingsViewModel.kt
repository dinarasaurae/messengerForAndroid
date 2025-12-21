package com.example.messengerapp.ui.settings

import android.app.Application
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.messengerapp.utils.PreferencesManager

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val TAG = "SettingsViewModelLifecycle"

    private val preferencesManager = PreferencesManager(application.applicationContext)

    private val _isDarkMode = MutableLiveData<Boolean>()
    val isDarkMode: LiveData<Boolean> = _isDarkMode

    init {
        Log.d(TAG, "ViewModel initialized")
        loadThemeSettings()
    }

    private fun loadThemeSettings() {
        val isDark = preferencesManager.isDarkModeEnabled()
        _isDarkMode.value = isDark

        Log.d(TAG, "Theme settings loaded: isDarkMode=$isDark (not applied automatically)")
    }

    fun toggleTheme(isDarkMode: Boolean) {
        Log.d(TAG, "Toggling theme to: ${if (isDarkMode) "dark" else "light"}")

        _isDarkMode.value = isDarkMode
        preferencesManager.saveThemeMode(isDarkMode)

        val mode = if (isDarkMode) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }

        AppCompatDelegate.setDefaultNightMode(mode)
        Log.d(TAG, "Theme mode applied: $mode")
    }

    fun getCurrentThemeMode(): Int {
        return preferencesManager.getThemeMode()
    }

    override fun onCleared() {
        super.onCleared()
        Log.d(TAG, "ViewModel cleared")
    }
}