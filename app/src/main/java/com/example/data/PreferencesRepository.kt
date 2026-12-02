package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BoardTheme
import com.example.model.TokenStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "roshan_ludo_prefs")

data class UserPreferences(
    val musicEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val tripleSixForfeit: Boolean = true,
    val safeStarsEnabled: Boolean = true,
    val autoMoveSingleOption: Boolean = false,
    val boardTheme: BoardTheme = BoardTheme.ROYAL_WOOD,
    val tokenStyle: TokenStyle = TokenStyle.CLASSIC_PAWN,
    val unlockedTokenStyles: Set<String> = setOf(TokenStyle.CLASSIC_PAWN.name, TokenStyle.STAR_DISC.name),
    val matchesPlayed: Int = 0,
    val matchesWon: Int = 0,
    val coins: Int = 1000,
    val diamonds: Int = 50,
    val lastDailyBonusDay: Long = 0L,
    val lastFreeSpinDay: Long = 0L
) {
    val playerLevel: Int get() = 1 + (matchesWon / 2)
    fun canClaimDailyBonus(currentEpochDay: Long): Boolean = currentEpochDay > lastDailyBonusDay
    fun canFreeSpin(currentEpochDay: Long): Boolean = currentEpochDay > lastFreeSpinDay
    fun isTokenUnlocked(style: TokenStyle): Boolean =
        style.unlockCostCoins == 0 || style.name in unlockedTokenStyles
}

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val TRIPLE_SIX_FORFEIT = booleanPreferencesKey("triple_six_forfeit")
        val SAFE_STARS_ENABLED = booleanPreferencesKey("safe_stars_enabled")
        val AUTO_MOVE_SINGLE = booleanPreferencesKey("auto_move_single")
        val BOARD_THEME = stringPreferencesKey("board_theme")
        val TOKEN_STYLE = stringPreferencesKey("token_style")
        val UNLOCKED_TOKENS = stringSetPreferencesKey("unlocked_tokens")
        val MATCHES_PLAYED = intPreferencesKey("matches_played")
        val MATCHES_WON = intPreferencesKey("matches_won")
        val COINS = intPreferencesKey("coins")
        val DIAMONDS = intPreferencesKey("diamonds")
        val LAST_DAILY_BONUS_DAY = longPreferencesKey("last_daily_bonus_day")
        val LAST_FREE_SPIN_DAY = longPreferencesKey("last_free_spin_day")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val themeName = prefs[Keys.BOARD_THEME] ?: BoardTheme.ROYAL_WOOD.name
        val theme = BoardTheme.entries.firstOrNull { it.name == themeName } ?: BoardTheme.ROYAL_WOOD

        val tokenName = prefs[Keys.TOKEN_STYLE] ?: TokenStyle.CLASSIC_PAWN.name
        val token = TokenStyle.entries.firstOrNull { it.name == tokenName } ?: TokenStyle.CLASSIC_PAWN

        val unlocked = prefs[Keys.UNLOCKED_TOKENS]
            ?: setOf(TokenStyle.CLASSIC_PAWN.name, TokenStyle.STAR_DISC.name)

        UserPreferences(
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            tripleSixForfeit = prefs[Keys.TRIPLE_SIX_FORFEIT] ?: true,
            safeStarsEnabled = prefs[Keys.SAFE_STARS_ENABLED] ?: true,
            autoMoveSingleOption = prefs[Keys.AUTO_MOVE_SINGLE] ?: false,
            boardTheme = theme,
            tokenStyle = token,
            unlockedTokenStyles = unlocked,
            matchesPlayed = prefs[Keys.MATCHES_PLAYED] ?: 0,
            matchesWon = prefs[Keys.MATCHES_WON] ?: 0,
            coins = prefs[Keys.COINS] ?: 1000,
            diamonds = prefs[Keys.DIAMONDS] ?: 50,
            lastDailyBonusDay = prefs[Keys.LAST_DAILY_BONUS_DAY] ?: 0L,
            lastFreeSpinDay = prefs[Keys.LAST_FREE_SPIN_DAY] ?: 0L
        )
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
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

    suspend fun setBoardTheme(theme: BoardTheme) {
        context.dataStore.edit { it[Keys.BOARD_THEME] = theme.name }
    }

    suspend fun selectOrUnlockTokenStyle(style: TokenStyle): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val currentUnlocked = prefs[Keys.UNLOCKED_TOKENS]
                ?: setOf(TokenStyle.CLASSIC_PAWN.name, TokenStyle.STAR_DISC.name)
            if (style.unlockCostCoins == 0 || style.name in currentUnlocked) {
                prefs[Keys.TOKEN_STYLE] = style.name
                success = true
            } else {
                val currentCoins = prefs[Keys.COINS] ?: 1000
                if (currentCoins >= style.unlockCostCoins) {
                    prefs[Keys.COINS] = currentCoins - style.unlockCostCoins
                    prefs[Keys.UNLOCKED_TOKENS] = currentUnlocked + style.name
                    prefs[Keys.TOKEN_STYLE] = style.name
                    success = true
                }
            }
        }
        return success
    }

    suspend fun claimDailyBonus(currentEpochDay: Long, amount: Int = 500): Boolean {
        var claimed = false
        context.dataStore.edit { prefs ->
            val lastDay = prefs[Keys.LAST_DAILY_BONUS_DAY] ?: 0L
            if (currentEpochDay > lastDay) {
                prefs[Keys.LAST_DAILY_BONUS_DAY] = currentEpochDay
                prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 1000) + amount
                claimed = true
            }
        }
        return claimed
    }

    suspend fun performSpinReward(
        currentEpochDay: Long,
        useFreeSpin: Boolean,
        spinCostCoins: Int,
        coinsWon: Int,
        diamondsWon: Int
    ): Boolean {
        var ok = false
        context.dataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 1000
            val currentDiamonds = prefs[Keys.DIAMONDS] ?: 50
            if (useFreeSpin) {
                val lastSpin = prefs[Keys.LAST_FREE_SPIN_DAY] ?: 0L
                if (currentEpochDay > lastSpin) {
                    prefs[Keys.LAST_FREE_SPIN_DAY] = currentEpochDay
                    prefs[Keys.COINS] = currentCoins + coinsWon
                    prefs[Keys.DIAMONDS] = currentDiamonds + diamondsWon
                    ok = true
                }
            } else if (currentCoins >= spinCostCoins) {
                prefs[Keys.COINS] = currentCoins - spinCostCoins + coinsWon
                prefs[Keys.DIAMONDS] = currentDiamonds + diamondsWon
                ok = true
            }
        }
        return ok
    }

    suspend fun resetStats() {
        context.dataStore.edit { prefs ->
            prefs[Keys.MATCHES_PLAYED] = 0
            prefs[Keys.MATCHES_WON] = 0
        }
    }

    suspend fun recordMatchResult(humanWon: Boolean, rewardCoins: Int = 0) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MATCHES_PLAYED] = (prefs[Keys.MATCHES_PLAYED] ?: 0) + 1
            if (humanWon) {
                prefs[Keys.MATCHES_WON] = (prefs[Keys.MATCHES_WON] ?: 0) + 1
                if (rewardCoins > 0) {
                    prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 1000) + rewardCoins
                }
            }
        }
    }
}
