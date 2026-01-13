package com.example.messengerapp.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

class PreferencesManager(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "messenger_app_preferences"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_STATUS = "user_status"
        private const val KEY_THEME_MODE = "theme_mode"
    }

    fun saveUserName(name: String) {
        preferences.edit { putString(KEY_USER_NAME, name) }
    }

    fun getUserName(): String {
        return preferences.getString(KEY_USER_NAME, "TORONTOTOKYO ZXC") ?: "TORONTOTOKYO ZXC"
    }

    fun saveUserStatus(status: String) {
        preferences.edit { putString(KEY_USER_STATUS, status) }
    }

    fun getUserStatus(): String {
        return preferences.getString(KEY_USER_STATUS, "Online") ?: "Online"
    }

    fun saveThemeMode(isDarkMode: Boolean) {
        val mode = if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        preferences.edit { putInt(KEY_THEME_MODE, mode) }
    }

    fun getThemeMode(): Int {
        return preferences.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_NO)
    }

    fun isDarkModeEnabled(): Boolean {
        val currentMode = getThemeMode()
        return currentMode == AppCompatDelegate.MODE_NIGHT_YES
    }

    fun resetToDefaultLightTheme() {
        preferences.edit { remove(KEY_THEME_MODE) }
    }
}