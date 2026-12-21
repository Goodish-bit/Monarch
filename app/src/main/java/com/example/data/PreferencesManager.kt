package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.chess.BoardTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.monarchDataStore by preferencesDataStore(name = "monarch_prefs")

data class LocalPrefs(
    val darkMode: Boolean = true,
    val boardTheme: BoardTheme = BoardTheme.EMERALD_GLASS,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true
)

class PreferencesManager(private val context: Context) {
    private val keyDarkMode = booleanPreferencesKey("dark_mode")
    private val keyBoardTheme = stringPreferencesKey("board_theme")
    private val keySound = booleanPreferencesKey("sound_enabled")
    private val keyHaptics = booleanPreferencesKey("haptics_enabled")
    private val keyNotifications = booleanPreferencesKey("notifications_enabled")

    val prefsFlow: Flow<LocalPrefs> = context.monarchDataStore.data.map { prefs ->
        LocalPrefs(
            darkMode = prefs[keyDarkMode] ?: true,
            boardTheme = BoardTheme.fromNameSafe(prefs[keyBoardTheme] ?: BoardTheme.EMERALD_GLASS.name),
            soundEnabled = prefs[keySound] ?: true,
            hapticsEnabled = prefs[keyHaptics] ?: true,
            notificationsEnabled = prefs[keyNotifications] ?: true
        )
    }

    suspend fun save(
        darkMode: Boolean? = null,
        boardTheme: BoardTheme? = null,
        soundEnabled: Boolean? = null,
        hapticsEnabled: Boolean? = null,
        notificationsEnabled: Boolean? = null
    ) {
        context.monarchDataStore.edit { prefs ->
            darkMode?.let { prefs[keyDarkMode] = it }
            boardTheme?.let { prefs[keyBoardTheme] = it.name }
            soundEnabled?.let { prefs[keySound] = it }
            hapticsEnabled?.let { prefs[keyHaptics] = it }
            notificationsEnabled?.let { prefs[keyNotifications] = it }
        }
    }
}
