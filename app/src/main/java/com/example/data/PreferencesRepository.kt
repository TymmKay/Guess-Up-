package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.chezaDataStore: DataStore<Preferences> by preferencesDataStore(name = "sema_game_prefs")

enum class PlayMode(val title: String, val shortHint: String, val cardBanner: String) {
    QUICK_DESCRIBE(
        title = "Describe",
        shortHint = "Explain without saying the word",
        cardBanner = "DESCRIBE • DON'T SAY THE WORD"
    ),
    FOREHEAD_TILT(
        title = "Tilt",
        shortHint = "Hold at forehead and nod or tilt",
        cardBanner = "TILT • NOD DOWN = GOT IT"
    ),
    ACT_OUT(
        title = "Act Out",
        shortHint = "Mime silently without speaking",
        cardBanner = "ACT OUT • NO TALKING"
    )
}

enum class TiltSensitivity(
    val label: String,
    val triggerThreshold: Float,
    val neutralThreshold: Float
) {
    GENTLE("Gentle", 3.9f, 2.0f),
    STANDARD("Standard", 5.4f, 2.8f),
    FIRM("Firm", 6.8f, 3.3f)
}

data class UserGameSettings(
    val roundSeconds: Int = 60,
    val roundsPerTeam: Int = 2,
    val playMode: PlayMode = PlayMode.QUICK_DESCRIBE,
    val tiltEnabled: Boolean = true,
    val tiltSensitivity: TiltSensitivity = TiltSensitivity.STANDARD,
    val showCluesByDefault: Boolean = false,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val touchControlsEnabled: Boolean = true,
    val passPenaltyEnabled: Boolean = false,
    val maxPassesPerTurn: Int = 0, // 0 = unlimited
    val customNickname: String = ""
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val ROUND_SECONDS = intPreferencesKey("round_seconds")
        val ROUNDS_PER_TEAM = intPreferencesKey("rounds_per_team")
        val PLAY_MODE = stringPreferencesKey("play_mode")
        val TILT_ENABLED = booleanPreferencesKey("tilt_enabled")
        val TILT_SENSITIVITY = stringPreferencesKey("tilt_sensitivity")
        val SHOW_CLUES_BY_DEFAULT = booleanPreferencesKey("show_clues_by_default")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val TOUCH_CONTROLS_ENABLED = booleanPreferencesKey("touch_controls_enabled")
        val PASS_PENALTY_ENABLED = booleanPreferencesKey("pass_penalty_enabled")
        val MAX_PASSES_PER_TURN = intPreferencesKey("max_passes_per_turn")
        val CUSTOM_NICKNAME = stringPreferencesKey("custom_nickname")
    }

    val settingsFlow: Flow<UserGameSettings> = context.chezaDataStore.data.map { prefs ->
        val rawMode = prefs[Keys.PLAY_MODE]
        val parsedMode = enumValues<PlayMode>().firstOrNull { it.name == rawMode }
            ?: PlayMode.QUICK_DESCRIBE
        val rawSensitivity = prefs[Keys.TILT_SENSITIVITY]
        val parsedSensitivity = enumValues<TiltSensitivity>().firstOrNull { it.name == rawSensitivity }
            ?: TiltSensitivity.STANDARD
        UserGameSettings(
            roundSeconds = (prefs[Keys.ROUND_SECONDS] ?: 60).coerceIn(10, 300),
            roundsPerTeam = (prefs[Keys.ROUNDS_PER_TEAM] ?: 2).coerceIn(1, 5),
            playMode = parsedMode,
            tiltEnabled = prefs[Keys.TILT_ENABLED] ?: true,
            tiltSensitivity = parsedSensitivity,
            showCluesByDefault = prefs[Keys.SHOW_CLUES_BY_DEFAULT] ?: false,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            touchControlsEnabled = prefs[Keys.TOUCH_CONTROLS_ENABLED] ?: true,
            passPenaltyEnabled = prefs[Keys.PASS_PENALTY_ENABLED] ?: false,
            maxPassesPerTurn = (prefs[Keys.MAX_PASSES_PER_TURN] ?: 0).coerceIn(0, 10),
            customNickname = prefs[Keys.CUSTOM_NICKNAME] ?: ""
        )
    }

    suspend fun saveRoundSeconds(seconds: Int) {
        context.chezaDataStore.edit { it[Keys.ROUND_SECONDS] = seconds.coerceIn(10, 300) }
    }

    suspend fun saveRoundsPerTeam(rounds: Int) {
        context.chezaDataStore.edit { it[Keys.ROUNDS_PER_TEAM] = rounds.coerceIn(1, 5) }
    }

    suspend fun savePlayMode(mode: PlayMode) {
        context.chezaDataStore.edit { it[Keys.PLAY_MODE] = mode.name }
    }

    suspend fun saveTiltEnabled(enabled: Boolean) {
        context.chezaDataStore.edit { it[Keys.TILT_ENABLED] = enabled }
    }

    suspend fun saveTiltSensitivity(sensitivity: TiltSensitivity) {
        context.chezaDataStore.edit { it[Keys.TILT_SENSITIVITY] = sensitivity.name }
    }

    suspend fun saveShowCluesByDefault(enabled: Boolean) {
        context.chezaDataStore.edit { it[Keys.SHOW_CLUES_BY_DEFAULT] = enabled }
    }

    suspend fun saveSoundEnabled(enabled: Boolean) {
        context.chezaDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun saveHapticsEnabled(enabled: Boolean) {
        context.chezaDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun saveTouchControlsEnabled(enabled: Boolean) {
        context.chezaDataStore.edit { it[Keys.TOUCH_CONTROLS_ENABLED] = enabled }
    }

    suspend fun savePassPenaltyEnabled(enabled: Boolean) {
        context.chezaDataStore.edit { it[Keys.PASS_PENALTY_ENABLED] = enabled }
    }

    suspend fun saveMaxPassesPerTurn(maxPasses: Int) {
        context.chezaDataStore.edit { it[Keys.MAX_PASSES_PER_TURN] = maxPasses.coerceIn(0, 10) }
    }

    suspend fun saveCustomNickname(name: String) {
        context.chezaDataStore.edit { it[Keys.CUSTOM_NICKNAME] = name.trim().take(30) }
    }
}
