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

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pulse_blocks_prefs")

data class PlayerStats(
    val arcadeHighScore: Int = 0,
    val blitzHighScore: Int = 0,
    val bestCombo: Int = 0,
    val totalLinesCleared: Int = 0,
    val gamesPlayed: Int = 0,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
)

class GamePreferencesRepository(private val context: Context) {

    private object Keys {
        val ARCADE_HIGH_SCORE = intPreferencesKey("arcade_high_score")
        val BLITZ_HIGH_SCORE = intPreferencesKey("blitz_high_score")
        val BEST_COMBO = intPreferencesKey("best_combo")
        val TOTAL_LINES = intPreferencesKey("total_lines_cleared")
        val GAMES_PLAYED = intPreferencesKey("games_played")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    }

    val statsFlow: Flow<PlayerStats> = context.dataStore.data.map { prefs ->
        PlayerStats(
            arcadeHighScore = prefs[Keys.ARCADE_HIGH_SCORE] ?: 0,
            blitzHighScore = prefs[Keys.BLITZ_HIGH_SCORE] ?: 0,
            bestCombo = prefs[Keys.BEST_COMBO] ?: 0,
            totalLinesCleared = prefs[Keys.TOTAL_LINES] ?: 0,
            gamesPlayed = prefs[Keys.GAMES_PLAYED] ?: 0,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
        )
    }

    suspend fun recordGameProgress(
        isBlitz: Boolean,
        score: Int,
        maxCombo: Int,
        linesClearedDelta: Int,
        incrementGamesPlayed: Boolean,
    ) {
        context.dataStore.edit { prefs ->
            if (isBlitz) {
                val prev = prefs[Keys.BLITZ_HIGH_SCORE] ?: 0
                if (score > prev) prefs[Keys.BLITZ_HIGH_SCORE] = score
            } else {
                val prev = prefs[Keys.ARCADE_HIGH_SCORE] ?: 0
                if (score > prev) prefs[Keys.ARCADE_HIGH_SCORE] = score
            }
            val prevCombo = prefs[Keys.BEST_COMBO] ?: 0
            if (maxCombo > prevCombo) prefs[Keys.BEST_COMBO] = maxCombo
            if (linesClearedDelta > 0) {
                prefs[Keys.TOTAL_LINES] = (prefs[Keys.TOTAL_LINES] ?: 0) + linesClearedDelta
            }
            if (incrementGamesPlayed) {
                prefs[Keys.GAMES_PLAYED] = (prefs[Keys.GAMES_PLAYED] ?: 0) + 1
            }
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }
}
