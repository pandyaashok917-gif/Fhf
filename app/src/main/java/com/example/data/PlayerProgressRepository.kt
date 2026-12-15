package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AiDifficulty
import com.example.model.BoardSize
import com.example.model.BoardThemes
import com.example.model.CustomColorConfig
import com.example.model.CustomDesignSpec
import com.example.model.DesignStudioEngine
import com.example.model.GameMode
import com.example.model.MatchHistoryEntry
import com.example.model.MatchOutcome
import com.example.model.PlayerAvatar
import com.example.model.PlayerStats
import com.example.model.PowerUpType
import com.example.model.RuleVariant
import com.example.model.StudioPresetCombo
import com.example.model.TokenColorPalettes
import com.example.model.TokenStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shunyaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "shunya_chaukdi_prefs"
)

class PlayerProgressRepository(private val context: Context) {

    private object Keys {
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val AVATAR_ID = stringPreferencesKey("avatar_id")
        val XP = intPreferencesKey("player_xp")
        val COIN_BALANCE = intPreferencesKey("coin_balance")
        val TOTAL_WINS = intPreferencesKey("total_wins")
        val TOTAL_LOSSES = intPreferencesKey("total_losses")
        val TOTAL_DRAWS = intPreferencesKey("total_draws")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val TOTAL_COINS_WON = intPreferencesKey("total_coins_won")
        val UNLOCKED_THEMES = stringSetPreferencesKey("unlocked_themes")
        val SELECTED_THEME = stringPreferencesKey("selected_theme")
        val UNLOCKED_TOKENS = stringSetPreferencesKey("unlocked_tokens")
        val SELECTED_TOKEN = stringPreferencesKey("selected_token")
        val UNLOCKED_PALETTES = stringSetPreferencesKey("unlocked_palettes")
        val SELECTED_PALETTE = stringPreferencesKey("selected_palette")
        val CUSTOM_COLOR_ENABLED = booleanPreferencesKey("custom_color_enabled")
        val CUSTOM_COLOR_INDEX = intPreferencesKey("custom_color_index")
        val CUSTOM_ACCENT_HUE = floatPreferencesKey("custom_accent_hue")
        val CUSTOM_ACCENT_SAT = floatPreferencesKey("custom_accent_sat")
        val CUSTOM_ACCENT_VAL = floatPreferencesKey("custom_accent_val")
        val CUSTOM_X_HUE = floatPreferencesKey("custom_x_hue")
        val CUSTOM_O_HUE = floatPreferencesKey("custom_o_hue")
        val CUSTOM_DESIGN_ENABLED = booleanPreferencesKey("custom_design_enabled")
        val CUSTOM_DESIGN_ID = intPreferencesKey("custom_design_id")
        val BOMB_CHARGES = intPreferencesKey("bomb_charges")
        val SHIELD_CHARGES = intPreferencesKey("shield_charges")
        val DOUBLE_CHARGES = intPreferencesKey("double_charges")
        val SOLVED_PUZZLES = stringSetPreferencesKey("solved_puzzles")
        val DEFEATED_BOSSES = stringSetPreferencesKey("defeated_bosses")
        val TOURNAMENTS_WON = intPreferencesKey("tournaments_won")
        val REVERSE_WINS = intPreferencesKey("reverse_wins")
        val SIZE_CLASH_WINS = intPreferencesKey("size_clash_wins")
        val ULTIMATE_WINS = intPreferencesKey("ultimate_wins")
        val SAVED_STUDIO_COMBOS = stringPreferencesKey("saved_studio_combos")
        val POWERUPS_USED = intPreferencesKey("powerups_used")
        val CLAIMED_MISSIONS = stringSetPreferencesKey("claimed_missions")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val LAST_DAILY_CLAIM_DAY = longPreferencesKey("last_daily_claim_day")
        val LAST_SPIN_EPOCH_MILLIS = longPreferencesKey("last_spin_epoch_millis")
        val LAST_SCRATCH_EPOCH_MILLIS = longPreferencesKey("last_scratch_epoch_millis")
        val RECENT_MATCHES = stringPreferencesKey("recent_matches")
    }

    val statsFlow: Flow<PlayerStats> = context.shunyaDataStore.data.map { prefs ->
        val designId = prefs[Keys.CUSTOM_DESIGN_ID] ?: 1
        val designEnabled = prefs[Keys.CUSTOM_DESIGN_ENABLED] ?: false
        val colorCfg = CustomColorConfig(
            enabled = prefs[Keys.CUSTOM_COLOR_ENABLED] ?: false,
            colorIndex = prefs[Keys.CUSTOM_COLOR_INDEX] ?: 1,
            accentHue = prefs[Keys.CUSTOM_ACCENT_HUE] ?: 185f,
            accentSat = prefs[Keys.CUSTOM_ACCENT_SAT] ?: 0.85f,
            accentVal = prefs[Keys.CUSTOM_ACCENT_VAL] ?: 0.96f,
            xHue = prefs[Keys.CUSTOM_X_HUE] ?: 352f,
            oHue = prefs[Keys.CUSTOM_O_HUE] ?: 172f
        )

        PlayerStats(
            playerName = prefs[Keys.PLAYER_NAME] ?: "Champion",
            avatarId = prefs[Keys.AVATAR_ID] ?: PlayerAvatar.CROWN.id,
            xp = prefs[Keys.XP] ?: 0,
            coinBalance = prefs[Keys.COIN_BALANCE] ?: 500,
            totalWins = prefs[Keys.TOTAL_WINS] ?: 0,
            totalLosses = prefs[Keys.TOTAL_LOSSES] ?: 0,
            totalDraws = prefs[Keys.TOTAL_DRAWS] ?: 0,
            currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0,
            bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
            totalCoinsWon = prefs[Keys.TOTAL_COINS_WON] ?: 0,
            unlockedThemeIds = prefs[Keys.UNLOCKED_THEMES] ?: setOf(BoardThemes.ROYAL_INDIGO.id),
            selectedThemeId = prefs[Keys.SELECTED_THEME] ?: BoardThemes.ROYAL_INDIGO.id,
            unlockedTokenIds = prefs[Keys.UNLOCKED_TOKENS] ?: setOf(TokenStyle.CLASSIC.id),
            selectedTokenId = prefs[Keys.SELECTED_TOKEN] ?: TokenStyle.CLASSIC.id,
            unlockedPaletteIds = prefs[Keys.UNLOCKED_PALETTES] ?: setOf(TokenColorPalettes.THEME_DEFAULT.id),
            selectedPaletteId = prefs[Keys.SELECTED_PALETTE] ?: TokenColorPalettes.THEME_DEFAULT.id,
            customColorConfig = colorCfg,
            customDesignSpec = DesignStudioEngine.designForId(designId, enabled = designEnabled),
            bombCharges = prefs[Keys.BOMB_CHARGES] ?: 2,
            shieldCharges = prefs[Keys.SHIELD_CHARGES] ?: 2,
            doubleTurnCharges = prefs[Keys.DOUBLE_CHARGES] ?: 2,
            solvedPuzzleIds = prefs[Keys.SOLVED_PUZZLES] ?: emptySet(),
            defeatedBossIds = prefs[Keys.DEFEATED_BOSSES] ?: emptySet(),
            tournamentsWonCount = prefs[Keys.TOURNAMENTS_WON] ?: 0,
            reverseWinsCount = prefs[Keys.REVERSE_WINS] ?: 0,
            sizeClashWinsCount = prefs[Keys.SIZE_CLASH_WINS] ?: 0,
            ultimateWinsCount = prefs[Keys.ULTIMATE_WINS] ?: 0,
            savedStudioCombos = decodeCombos(prefs[Keys.SAVED_STUDIO_COMBOS] ?: ""),
            powerUpsUsedCount = prefs[Keys.POWERUPS_USED] ?: 0,
            claimedMissionIds = prefs[Keys.CLAIMED_MISSIONS] ?: emptySet(),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            lastDailyClaimDay = prefs[Keys.LAST_DAILY_CLAIM_DAY] ?: -1L,
            lastSpinEpochMillis = prefs[Keys.LAST_SPIN_EPOCH_MILLIS] ?: 0L,
            lastScratchEpochMillis = prefs[Keys.LAST_SCRATCH_EPOCH_MILLIS] ?: 0L,
            recentMatches = decodeHistory(prefs[Keys.RECENT_MATCHES] ?: "")
        )
    }

    suspend fun updateProfile(name: String, avatarId: String) {
        val cleanName = name.trim().take(18).ifBlank { "Champion" }
        context.shunyaDataStore.edit { prefs ->
            prefs[Keys.PLAYER_NAME] = cleanName
            prefs[Keys.AVATAR_ID] = avatarId
        }
    }

    suspend fun deductCoins(amount: Int) {
        if (amount <= 0) return
        context.shunyaDataStore.edit { prefs ->
            val current = prefs[Keys.COIN_BALANCE] ?: 500
            prefs[Keys.COIN_BALANCE] = (current - amount).coerceAtLeast(0)
        }
    }

    suspend fun addCoins(amount: Int) {
        if (amount <= 0) return
        context.shunyaDataStore.edit { prefs ->
            val current = prefs[Keys.COIN_BALANCE] ?: 500
            prefs[Keys.COIN_BALANCE] = current + amount
        }
    }

    suspend fun recordMatchResult(
        entry: MatchHistoryEntry,
        isHumanWin: Boolean,
        isHumanLoss: Boolean,
        isDraw: Boolean,
        coinsCredited: Int,
        xpEarned: Int
    ) {
        context.shunyaDataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COIN_BALANCE] ?: 500
            prefs[Keys.COIN_BALANCE] = (currentCoins + coinsCredited).coerceAtLeast(0)

            val currentXp = prefs[Keys.XP] ?: 0
            prefs[Keys.XP] = currentXp + xpEarned

            if (coinsCredited > 0) {
                val totalWon = prefs[Keys.TOTAL_COINS_WON] ?: 0
                prefs[Keys.TOTAL_COINS_WON] = totalWon + coinsCredited
            }

            if (entry.mode == GameMode.VS_AI) {
                val wins = prefs[Keys.TOTAL_WINS] ?: 0
                val losses = prefs[Keys.TOTAL_LOSSES] ?: 0
                val draws = prefs[Keys.TOTAL_DRAWS] ?: 0
                val streak = prefs[Keys.CURRENT_STREAK] ?: 0
                val bestStreak = prefs[Keys.BEST_STREAK] ?: 0

                when {
                    isHumanWin -> {
                        val nextStreak = streak + 1
                        prefs[Keys.TOTAL_WINS] = wins + 1
                        prefs[Keys.CURRENT_STREAK] = nextStreak
                        if (nextStreak > bestStreak) {
                            prefs[Keys.BEST_STREAK] = nextStreak
                        }
                    }
                    isHumanLoss -> {
                        prefs[Keys.TOTAL_LOSSES] = losses + 1
                        prefs[Keys.CURRENT_STREAK] = 0
                    }
                    isDraw -> {
                        prefs[Keys.TOTAL_DRAWS] = draws + 1
                    }
                }
            } else {
                if (isDraw) {
                    prefs[Keys.TOTAL_DRAWS] = (prefs[Keys.TOTAL_DRAWS] ?: 0) + 1
                }
            }

            val existing = decodeHistory(prefs[Keys.RECENT_MATCHES] ?: "")
            val updated = (listOf(entry) + existing).take(15)
            prefs[Keys.RECENT_MATCHES] = encodeHistory(updated)
        }
    }

    suspend fun unlockAndSelectTheme(themeId: String, price: Int): Boolean {
        var success = false
        context.shunyaDataStore.edit { prefs ->
            val unlocked = prefs[Keys.UNLOCKED_THEMES] ?: setOf(BoardThemes.ROYAL_INDIGO.id)
            if (themeId in unlocked) {
                prefs[Keys.SELECTED_THEME] = themeId
                prefs[Keys.CUSTOM_COLOR_ENABLED] = false
                success = true
            } else {
                val balance = prefs[Keys.COIN_BALANCE] ?: 500
                if (balance >= price) {
                    prefs[Keys.COIN_BALANCE] = balance - price
                    prefs[Keys.UNLOCKED_THEMES] = unlocked + themeId
                    prefs[Keys.SELECTED_THEME] = themeId
                    prefs[Keys.CUSTOM_COLOR_ENABLED] = false
                    success = true
                }
            }
        }
        return success
    }

    suspend fun unlockAndSelectToken(tokenId: String, price: Int): Boolean {
        var success = false
        context.shunyaDataStore.edit { prefs ->
            val unlocked = prefs[Keys.UNLOCKED_TOKENS] ?: setOf(TokenStyle.CLASSIC.id)
            if (tokenId in unlocked) {
                prefs[Keys.SELECTED_TOKEN] = tokenId
                prefs[Keys.CUSTOM_DESIGN_ENABLED] = false
                success = true
            } else {
                val balance = prefs[Keys.COIN_BALANCE] ?: 500
                if (balance >= price) {
                    prefs[Keys.COIN_BALANCE] = balance - price
                    prefs[Keys.UNLOCKED_TOKENS] = unlocked + tokenId
                    prefs[Keys.SELECTED_TOKEN] = tokenId
                    prefs[Keys.CUSTOM_DESIGN_ENABLED] = false
                    success = true
                }
            }
        }
        return success
    }

    suspend fun unlockAndSelectPalette(paletteId: String, price: Int): Boolean {
        var success = false
        context.shunyaDataStore.edit { prefs ->
            val unlocked = prefs[Keys.UNLOCKED_PALETTES] ?: setOf(TokenColorPalettes.THEME_DEFAULT.id)
            if (paletteId in unlocked) {
                prefs[Keys.SELECTED_PALETTE] = paletteId
                prefs[Keys.CUSTOM_COLOR_ENABLED] = false
                success = true
            } else {
                val balance = prefs[Keys.COIN_BALANCE] ?: 500
                if (balance >= price) {
                    prefs[Keys.COIN_BALANCE] = balance - price
                    prefs[Keys.UNLOCKED_PALETTES] = unlocked + paletteId
                    prefs[Keys.SELECTED_PALETTE] = paletteId
                    prefs[Keys.CUSTOM_COLOR_ENABLED] = false
                    success = true
                }
            }
        }
        return success
    }

    suspend fun saveCustomColorConfig(config: CustomColorConfig) {
        context.shunyaDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_COLOR_ENABLED] = config.enabled
            prefs[Keys.CUSTOM_COLOR_INDEX] = config.colorIndex
            prefs[Keys.CUSTOM_ACCENT_HUE] = config.accentHue
            prefs[Keys.CUSTOM_ACCENT_SAT] = config.accentSat
            prefs[Keys.CUSTOM_ACCENT_VAL] = config.accentVal
            prefs[Keys.CUSTOM_X_HUE] = config.xHue
            prefs[Keys.CUSTOM_O_HUE] = config.oHue
        }
    }

    suspend fun saveCustomDesignSpec(spec: CustomDesignSpec) {
        context.shunyaDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_DESIGN_ENABLED] = spec.enabled
            prefs[Keys.CUSTOM_DESIGN_ID] = spec.designId
        }
    }

    suspend fun buyPowerUpBundle(type: PowerUpType): Boolean {
        var bought = false
        context.shunyaDataStore.edit { prefs ->
            val balance = prefs[Keys.COIN_BALANCE] ?: 500
            if (balance >= type.bundlePrice) {
                prefs[Keys.COIN_BALANCE] = balance - type.bundlePrice
                val key = when (type) {
                    PowerUpType.BOMB -> Keys.BOMB_CHARGES
                    PowerUpType.SHIELD -> Keys.SHIELD_CHARGES
                    PowerUpType.DOUBLE_TURN -> Keys.DOUBLE_CHARGES
                }
                val current = prefs[key] ?: 2
                prefs[key] = current + type.bundleCount
                bought = true
            }
        }
        return bought
    }

    suspend fun consumePowerUp(type: PowerUpType): Boolean {
        var consumed = false
        context.shunyaDataStore.edit { prefs ->
            val key = when (type) {
                PowerUpType.BOMB -> Keys.BOMB_CHARGES
                PowerUpType.SHIELD -> Keys.SHIELD_CHARGES
                PowerUpType.DOUBLE_TURN -> Keys.DOUBLE_CHARGES
            }
            val current = prefs[key] ?: 2
            if (current > 0) {
                prefs[key] = current - 1
                prefs[Keys.POWERUPS_USED] = (prefs[Keys.POWERUPS_USED] ?: 0) + 1
                consumed = true
            }
        }
        return consumed
    }

    suspend fun grantRandomPowerUp(): PowerUpType {
        val chosen = PowerUpType.entries.random()
        context.shunyaDataStore.edit { prefs ->
            val key = when (chosen) {
                PowerUpType.BOMB -> Keys.BOMB_CHARGES
                PowerUpType.SHIELD -> Keys.SHIELD_CHARGES
                PowerUpType.DOUBLE_TURN -> Keys.DOUBLE_CHARGES
            }
            val current = prefs[key] ?: 2
            prefs[key] = current + 1
        }
        return chosen
    }

    suspend fun markPuzzleSolved(puzzleId: String, rewardCoins: Int, xpReward: Int): Boolean {
        var firstTime = false
        context.shunyaDataStore.edit { prefs ->
            val existing = prefs[Keys.SOLVED_PUZZLES] ?: emptySet()
            if (puzzleId !in existing) {
                prefs[Keys.SOLVED_PUZZLES] = existing + puzzleId
                val balance = prefs[Keys.COIN_BALANCE] ?: 500
                val totalWon = prefs[Keys.TOTAL_COINS_WON] ?: 0
                val xp = prefs[Keys.XP] ?: 0
                prefs[Keys.COIN_BALANCE] = balance + rewardCoins
                prefs[Keys.TOTAL_COINS_WON] = totalWon + rewardCoins
                prefs[Keys.XP] = xp + xpReward
                firstTime = true
            }
        }
        return firstTime
    }

    suspend fun markBossDefeated(bossId: String, rewardCoins: Int, xpReward: Int): Boolean {
        var firstTime = false
        context.shunyaDataStore.edit { prefs ->
            val existing = prefs[Keys.DEFEATED_BOSSES] ?: emptySet()
            val bonus = if (bossId !in existing) rewardCoins else rewardCoins / 3
            if (bossId !in existing) {
                prefs[Keys.DEFEATED_BOSSES] = existing + bossId
                firstTime = true
            }
            val balance = prefs[Keys.COIN_BALANCE] ?: 500
            val totalWon = prefs[Keys.TOTAL_COINS_WON] ?: 0
            val xp = prefs[Keys.XP] ?: 0
            prefs[Keys.COIN_BALANCE] = balance + bonus
            prefs[Keys.TOTAL_COINS_WON] = totalWon + bonus
            prefs[Keys.XP] = xp + xpReward
        }
        return firstTime
    }

    suspend fun recordScratchReward(nowMillis: Long, cooldownMillis: Long, rewardCoins: Int, bonusPowerUp: Boolean): PowerUpType? {
        var grantedPowerUp: PowerUpType? = null
        context.shunyaDataStore.edit { prefs ->
            val last = prefs[Keys.LAST_SCRATCH_EPOCH_MILLIS] ?: 0L
            if (nowMillis - last >= cooldownMillis) {
                val balance = prefs[Keys.COIN_BALANCE] ?: 500
                val totalWon = prefs[Keys.TOTAL_COINS_WON] ?: 0
                prefs[Keys.COIN_BALANCE] = balance + rewardCoins
                prefs[Keys.TOTAL_COINS_WON] = totalWon + rewardCoins
                prefs[Keys.LAST_SCRATCH_EPOCH_MILLIS] = nowMillis
                if (bonusPowerUp) {
                    val chosen = PowerUpType.entries.random()
                    val key = when (chosen) {
                        PowerUpType.BOMB -> Keys.BOMB_CHARGES
                        PowerUpType.SHIELD -> Keys.SHIELD_CHARGES
                        PowerUpType.DOUBLE_TURN -> Keys.DOUBLE_CHARGES
                    }
                    prefs[key] = (prefs[key] ?: 2) + 1
                    grantedPowerUp = chosen
                }
            }
        }
        return grantedPowerUp
    }

    suspend fun recordTournamentWin(rewardCoins: Int, xpReward: Int) {
        context.shunyaDataStore.edit { prefs ->
            prefs[Keys.TOURNAMENTS_WON] = (prefs[Keys.TOURNAMENTS_WON] ?: 0) + 1
            prefs[Keys.COIN_BALANCE] = (prefs[Keys.COIN_BALANCE] ?: 500) + rewardCoins
            prefs[Keys.TOTAL_COINS_WON] = (prefs[Keys.TOTAL_COINS_WON] ?: 0) + rewardCoins
            prefs[Keys.XP] = (prefs[Keys.XP] ?: 0) + xpReward
        }
    }

    suspend fun recordVariantWin(variant: RuleVariant) {
        val key = when (variant) {
            RuleVariant.REVERSE -> Keys.REVERSE_WINS
            RuleVariant.SIZE_CLASH -> Keys.SIZE_CLASH_WINS
            RuleVariant.ULTIMATE_9X9 -> Keys.ULTIMATE_WINS
            else -> return
        }
        context.shunyaDataStore.edit { prefs ->
            prefs[key] = (prefs[key] ?: 0) + 1
        }
    }

    suspend fun saveStudioCombo(colorIndex: Int, designId: Int) {
        context.shunyaDataStore.edit { prefs ->
            val current = decodeCombos(prefs[Keys.SAVED_STUDIO_COMBOS] ?: "").toMutableList()
            current.removeAll { it.colorIndex == colorIndex && it.designId == designId }
            val next = (listOf(StudioPresetCombo("Mix #${colorIndex}/${designId}", colorIndex, designId)) + current).take(4)
            prefs[Keys.SAVED_STUDIO_COMBOS] = encodeCombos(next)
        }
    }

    suspend fun removeStudioCombo(colorIndex: Int, designId: Int) {
        context.shunyaDataStore.edit { prefs ->
            val updated = decodeCombos(prefs[Keys.SAVED_STUDIO_COMBOS] ?: "")
                .filterNot { it.colorIndex == colorIndex && it.designId == designId }
            prefs[Keys.SAVED_STUDIO_COMBOS] = encodeCombos(updated)
        }
    }

    suspend fun claimMissionReward(missionId: String, rewardCoins: Int): Boolean {
        var claimed = false
        context.shunyaDataStore.edit { prefs ->
            val existing = prefs[Keys.CLAIMED_MISSIONS] ?: emptySet()
            if (missionId !in existing) {
                val balance = prefs[Keys.COIN_BALANCE] ?: 500
                val totalWon = prefs[Keys.TOTAL_COINS_WON] ?: 0
                prefs[Keys.COIN_BALANCE] = balance + rewardCoins
                prefs[Keys.TOTAL_COINS_WON] = totalWon + rewardCoins
                prefs[Keys.CLAIMED_MISSIONS] = existing + missionId
                claimed = true
            }
        }
        return claimed
    }

    suspend fun claimDailyBonus(todayEpochDay: Long, reward: Int): Boolean {
        var claimed = false
        context.shunyaDataStore.edit { prefs ->
            val lastDay = prefs[Keys.LAST_DAILY_CLAIM_DAY] ?: -1L
            if (todayEpochDay > lastDay) {
                val balance = prefs[Keys.COIN_BALANCE] ?: 500
                prefs[Keys.COIN_BALANCE] = balance + reward
                prefs[Keys.LAST_DAILY_CLAIM_DAY] = todayEpochDay
                claimed = true
            }
        }
        return claimed
    }

    suspend fun recordSpinReward(nowMillis: Long, cooldownMillis: Long, reward: Int): Boolean {
        var spun = false
        context.shunyaDataStore.edit { prefs ->
            val lastSpin = prefs[Keys.LAST_SPIN_EPOCH_MILLIS] ?: 0L
            if (nowMillis - lastSpin >= cooldownMillis) {
                val balance = prefs[Keys.COIN_BALANCE] ?: 500
                val totalWon = prefs[Keys.TOTAL_COINS_WON] ?: 0
                prefs[Keys.COIN_BALANCE] = balance + reward
                prefs[Keys.TOTAL_COINS_WON] = totalWon + reward
                prefs[Keys.LAST_SPIN_EPOCH_MILLIS] = nowMillis
                spun = true
            }
        }
        return spun
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.shunyaDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.shunyaDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun resetStats() {
        context.shunyaDataStore.edit { prefs ->
            prefs[Keys.XP] = 0
            prefs[Keys.TOTAL_WINS] = 0
            prefs[Keys.TOTAL_LOSSES] = 0
            prefs[Keys.TOTAL_DRAWS] = 0
            prefs[Keys.CURRENT_STREAK] = 0
            prefs[Keys.BEST_STREAK] = 0
            prefs[Keys.TOTAL_COINS_WON] = 0
            prefs[Keys.SOLVED_PUZZLES] = emptySet()
            prefs[Keys.POWERUPS_USED] = 0
            prefs[Keys.CLAIMED_MISSIONS] = emptySet()
            prefs[Keys.RECENT_MATCHES] = ""
        }
    }

    private fun encodeHistory(entries: List<MatchHistoryEntry>): String {
        return entries.joinToString(";") { e ->
            listOf(
                e.id.toString(),
                e.mode.name,
                e.difficulty?.name ?: "NONE",
                e.boardSize.name,
                e.outcome.name,
                e.coinsDelta.toString(),
                e.timestampMillis.toString()
            ).joinToString(",")
        }
    }

    private fun decodeHistory(raw: String): List<MatchHistoryEntry> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { item ->
            val parts = item.split(",")
            if (parts.size < 7) return@mapNotNull null
            runCatching {
                MatchHistoryEntry(
                    id = parts[0].toLong(),
                    mode = GameMode.valueOf(parts[1]),
                    difficulty = if (parts[2] == "NONE") null else AiDifficulty.valueOf(parts[2]),
                    boardSize = BoardSize.valueOf(parts[3]),
                    outcome = MatchOutcome.valueOf(parts[4]),
                    coinsDelta = parts[5].toInt(),
                    timestampMillis = parts[6].toLong()
                )
            }.getOrNull()
        }
    }

    private fun encodeCombos(combos: List<StudioPresetCombo>): String {
        return combos.joinToString(";") { "${it.colorIndex}:${it.designId}" }
    }

    private fun decodeCombos(raw: String): List<StudioPresetCombo> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size < 2) return@mapNotNull null
            val colorId = parts[0].toIntOrNull() ?: return@mapNotNull null
            val designId = parts[1].toIntOrNull() ?: return@mapNotNull null
            StudioPresetCombo("Mix #$colorId/$designId", colorId, designId)
        }
    }
}
