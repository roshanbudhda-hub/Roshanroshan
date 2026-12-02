package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "roshan_ludo_prefs")

data class UserPreferences(
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val tripleSixForfeit: Boolean = true,
    val safeStarsEnabled: Boolean = true,
    val autoMoveSingleOption: Boolean = false,
    val matchesPlayed: Int = 0,
    val matchesWon: Int = 0
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val TRIPLE_SIX_FORFEIT = booleanPreferencesKey("triple_six_forfeit")
        val SAFE_STARS_ENABLED = booleanPreferencesKey("safe_stars_enabled")
        val AUTO_MOVE_SINGLE = booleanPreferencesKey("auto_move_single")
        val MATCHES_PLAYED = intPreferencesKey("matches_played")
        val MATCHES_WON = intPreferencesKey("matches_won")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            tripleSixForfeit = prefs[Keys.TRIPLE_SIX_FORFEIT] ?: true,
            safeStarsEnabled = prefs[Keys.SAFE_STARS_ENABLED] ?: true,
            autoMoveSingleOption = prefs[Keys.AUTO_MOVE_SINGLE] ?: false,
            matchesPlayed = prefs[Keys.MATCHES_PLAYED] ?: 0,
            matchesWon = prefs[Keys.MATCHES_WON] ?: 0
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setTripleSixForfeit(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TRIPLE_SIX_FORFEIT] = enabled }
    }

    suspend fun setSafeStarsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SAFE_STARS_ENABLED] = enabled }
    }

    suspend fun setAutoMoveSingleOption(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_MOVE_SINGLE] = enabled }
    }

    suspend fun recordMatchResult(humanWon: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MATCHES_PLAYED] = (prefs[Keys.MATCHES_PLAYED] ?: 0) + 1
            if (humanWon) {
                prefs[Keys.MATCHES_WON] = (prefs[Keys.MATCHES_WON] ?: 0) + 1
            }
        }
    }
}
