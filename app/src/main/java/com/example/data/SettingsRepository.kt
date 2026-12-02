package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BoxerAppearance
import com.example.model.CmbBeltTier
import com.example.model.CmbTournamentProgress
import com.example.model.GloveCustomization
import com.example.model.GloveItem
import com.example.model.GloveLogo
import com.example.model.PlayerEconomy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ring_ko_settings")

data class UserSettings(
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val playerName: String = "Retador"
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val COINS = intPreferencesKey("player_coins")
        val OWNED_GLOVES = stringSetPreferencesKey("owned_glove_ids")
        val EQUIPPED_GLOVE = stringPreferencesKey("equipped_glove_id")
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val SKIN_PRESET_ID = stringPreferencesKey("skin_preset_id")
        val SKIN_TONE_IDX = intPreferencesKey("skin_tone_idx")
        val HAIR_COLOR_IDX = intPreferencesKey("hair_color_idx")
        val TRUNKS_COLOR_IDX = intPreferencesKey("trunks_color_idx")

        val GLOVE_CUSTOM_COLORS = booleanPreferencesKey("glove_custom_colors")
        val GLOVE_PRIMARY_IDX = intPreferencesKey("glove_primary_color_idx")
        val GLOVE_TRIM_IDX = intPreferencesKey("glove_trim_color_idx")
        val GLOVE_LOGO_ID = stringPreferencesKey("glove_logo_id")
        val GLOVE_CUSTOM_TEXT = stringPreferencesKey("glove_custom_text")

        val EARNED_CMB_BELTS = stringSetPreferencesKey("earned_cmb_belts")
        val ACTIVE_TOURNAMENT_ID = stringPreferencesKey("active_cmb_tournament_id")
        val ACTIVE_TOURNAMENT_STAGE = intPreferencesKey("active_cmb_tournament_stage")
        val ACTIVE_TOURNAMENT_ELIMINATED = booleanPreferencesKey("active_cmb_tournament_eliminated")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            playerName = prefs[Keys.PLAYER_NAME]?.takeIf { it.isNotBlank() } ?: "Retador"
        )
    }

    val economyFlow: Flow<PlayerEconomy> = context.dataStore.data.map { prefs ->
        val owned = prefs[Keys.OWNED_GLOVES]?.takeIf { it.isNotEmpty() } ?: setOf("classic_red")
        val equipped = prefs[Keys.EQUIPPED_GLOVE]?.takeIf { owned.contains(it) } ?: "classic_red"
        PlayerEconomy(
            coins = prefs[Keys.COINS] ?: 200,
            ownedGloveIds = owned,
            equippedGloveId = equipped
        )
    }

    val appearanceFlow: Flow<BoxerAppearance> = context.dataStore.data.map { prefs ->
        BoxerAppearance(
            presetId = prefs[Keys.SKIN_PRESET_ID] ?: "arcade_classic",
            skinToneIndex = prefs[Keys.SKIN_TONE_IDX] ?: 1,
            hairColorIndex = prefs[Keys.HAIR_COLOR_IDX] ?: 1,
            trunksColorIndex = prefs[Keys.TRUNKS_COLOR_IDX] ?: 0
        )
    }

    val gloveCustomizationFlow: Flow<GloveCustomization> = context.dataStore.data.map { prefs ->
        GloveCustomization(
            useCustomColors = prefs[Keys.GLOVE_CUSTOM_COLORS] ?: false,
            primaryColorIndex = prefs[Keys.GLOVE_PRIMARY_IDX] ?: 0,
            trimColorIndex = prefs[Keys.GLOVE_TRIM_IDX] ?: 0,
            logo = GloveLogo.byId(prefs[Keys.GLOVE_LOGO_ID]),
            customText = prefs[Keys.GLOVE_CUSTOM_TEXT] ?: ""
        )
    }

    val tournamentProgressFlow: Flow<CmbTournamentProgress> = context.dataStore.data.map { prefs ->
        CmbTournamentProgress(
            earnedBeltIds = prefs[Keys.EARNED_CMB_BELTS] ?: emptySet(),
            activeTournamentId = prefs[Keys.ACTIVE_TOURNAMENT_ID]?.takeIf { it.isNotBlank() },
            currentStageIndex = (prefs[Keys.ACTIVE_TOURNAMENT_STAGE] ?: 0).coerceIn(0, 2),
            eliminated = prefs[Keys.ACTIVE_TOURNAMENT_ELIMINATED] ?: false
        )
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

    suspend fun setPlayerName(name: String) {
        val cleaned = name.trim().take(18).ifBlank { "Retador" }
        context.dataStore.edit { prefs ->
            prefs[Keys.PLAYER_NAME] = cleaned
        }
    }

    suspend fun addCoins(amount: Int) {
        if (amount <= 0) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 200
            prefs[Keys.COINS] = current + amount
        }
    }

    suspend fun buyOrEquipGlove(glove: GloveItem): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 200
            val owned = (prefs[Keys.OWNED_GLOVES] ?: setOf("classic_red")) + "classic_red"
            if (owned.contains(glove.id)) {
                prefs[Keys.EQUIPPED_GLOVE] = glove.id
                success = true
            } else if (currentCoins >= glove.priceCoins) {
                prefs[Keys.COINS] = currentCoins - glove.priceCoins
                prefs[Keys.OWNED_GLOVES] = owned + glove.id
                prefs[Keys.EQUIPPED_GLOVE] = glove.id
                success = true
            }
        }
        return success
    }

    suspend fun saveAppearance(appearance: BoxerAppearance) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SKIN_PRESET_ID] = appearance.presetId
            prefs[Keys.SKIN_TONE_IDX] = appearance.skinToneIndex
            prefs[Keys.HAIR_COLOR_IDX] = appearance.hairColorIndex
            prefs[Keys.TRUNKS_COLOR_IDX] = appearance.trunksColorIndex
        }
    }

    suspend fun saveGloveCustomization(customization: GloveCustomization) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GLOVE_CUSTOM_COLORS] = customization.useCustomColors
            prefs[Keys.GLOVE_PRIMARY_IDX] = customization.primaryColorIndex
            prefs[Keys.GLOVE_TRIM_IDX] = customization.trimColorIndex
            prefs[Keys.GLOVE_LOGO_ID] = customization.logo.id
            prefs[Keys.GLOVE_CUSTOM_TEXT] = customization.customText.take(10)
        }
    }

    suspend fun startOrResetTournament(tournamentId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_TOURNAMENT_ID] = tournamentId
            prefs[Keys.ACTIVE_TOURNAMENT_STAGE] = 0
            prefs[Keys.ACTIVE_TOURNAMENT_ELIMINATED] = false
        }
    }

    suspend fun advanceTournamentStage(tournamentId: String, nextStageIndex: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_TOURNAMENT_ID] = tournamentId
            prefs[Keys.ACTIVE_TOURNAMENT_STAGE] = nextStageIndex.coerceIn(0, 2)
            prefs[Keys.ACTIVE_TOURNAMENT_ELIMINATED] = false
        }
    }

    suspend fun markTournamentEliminated(tournamentId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_TOURNAMENT_ID] = tournamentId
            prefs[Keys.ACTIVE_TOURNAMENT_ELIMINATED] = true
        }
    }

    suspend fun completeTournamentAndUnlockBelt(tier: CmbBeltTier, bonusCoins: Int) {
        context.dataStore.edit { prefs ->
            val currentBelts = prefs[Keys.EARNED_CMB_BELTS] ?: emptySet()
            prefs[Keys.EARNED_CMB_BELTS] = currentBelts + tier.id
            prefs[Keys.ACTIVE_TOURNAMENT_ID] = ""
            prefs[Keys.ACTIVE_TOURNAMENT_STAGE] = 0
            prefs[Keys.ACTIVE_TOURNAMENT_ELIMINATED] = false
            if (bonusCoins > 0) {
                val currentCoins = prefs[Keys.COINS] ?: 200
                prefs[Keys.COINS] = currentCoins + bonusCoins
            }
        }
    }
}
