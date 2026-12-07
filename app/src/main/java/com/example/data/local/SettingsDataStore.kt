package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.rihlaSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "rihla_settings"
)

data class AppSettings(
    val sfxVolume: Float = 0.85f,
    val musicVolume: Float = 0.45f,
    val textScale: Float = 1.0f,
    val animationsEnabled: Boolean = true,
    val difficultyLevel: Int = 2, // 1 = آسان, 2 = استاندارد, 3 = چالش‌برانگیز
    val masteryThresholdPercent: Int = 80, // Configurable 60..90%
    val showHarakat: Boolean = true,
    val themeMode: String = "SYSTEM" // SYSTEM, LIGHT, DARK
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val TEXT_SCALE = floatPreferencesKey("text_scale")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val DIFFICULTY_LEVEL = intPreferencesKey("difficulty_level")
        val MASTERY_THRESHOLD = intPreferencesKey("mastery_threshold")
        val SHOW_HARAKAT = booleanPreferencesKey("show_harakat")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val settingsFlow: Flow<AppSettings> = context.rihlaSettingsDataStore.data.map { prefs ->
        AppSettings(
            sfxVolume = prefs[Keys.SFX_VOLUME] ?: 0.85f,
            musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.45f,
            textScale = prefs[Keys.TEXT_SCALE] ?: 1.0f,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            difficultyLevel = prefs[Keys.DIFFICULTY_LEVEL] ?: 2,
            masteryThresholdPercent = prefs[Keys.MASTERY_THRESHOLD] ?: 80,
            showHarakat = prefs[Keys.SHOW_HARAKAT] ?: true,
            themeMode = prefs[Keys.THEME_MODE] ?: "SYSTEM"
        )
    }

    suspend fun setSfxVolume(value: Float) {
        context.rihlaSettingsDataStore.edit { it[Keys.SFX_VOLUME] = value.coerceIn(0f, 1f) }
    }

    suspend fun setMusicVolume(value: Float) {
        context.rihlaSettingsDataStore.edit { it[Keys.MUSIC_VOLUME] = value.coerceIn(0f, 1f) }
    }

    suspend fun setTextScale(value: Float) {
        context.rihlaSettingsDataStore.edit { it[Keys.TEXT_SCALE] = value.coerceIn(0.85f, 1.35f) }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        context.rihlaSettingsDataStore.edit { it[Keys.ANIMATIONS_ENABLED] = enabled }
    }

    suspend fun setDifficultyLevel(level: Int) {
        context.rihlaSettingsDataStore.edit { it[Keys.DIFFICULTY_LEVEL] = level.coerceIn(1, 3) }
    }

    suspend fun setMasteryThreshold(percent: Int) {
        context.rihlaSettingsDataStore.edit { it[Keys.MASTERY_THRESHOLD] = percent.coerceIn(60, 95) }
    }

    suspend fun setShowHarakat(show: Boolean) {
        context.rihlaSettingsDataStore.edit { it[Keys.SHOW_HARAKAT] = show }
    }

    suspend fun setThemeMode(mode: String) {
        context.rihlaSettingsDataStore.edit { it[Keys.THEME_MODE] = mode }
    }
}
