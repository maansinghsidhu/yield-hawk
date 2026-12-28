package com.northfield.yieldhawk.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.yieldHawkDataStore: DataStore<Preferences> by preferencesDataStore(name = "yieldhawk_prefs")

data class UserPreferencesSnapshot(
    val activeDealId: String? = null,
    val dynamicColorEnabled: Boolean = false,
    val debugProPreview: Boolean = false,
    val hasSeededSamples: Boolean = false,
    val lastSyncedEpochMs: Long? = null,
    val customPresetsJson: String = "",
)

class PreferencesStore(context: Context) {
    private val store = context.applicationContext.yieldHawkDataStore

    val preferencesFlow: Flow<UserPreferencesSnapshot> =
        store.data.map { prefs ->
            UserPreferencesSnapshot(
                activeDealId = prefs[KEY_ACTIVE_DEAL_ID],
                dynamicColorEnabled = prefs[KEY_DYNAMIC_COLOR] ?: false,
                debugProPreview = prefs[KEY_DEBUG_PRO_PREVIEW] ?: false,
                hasSeededSamples = prefs[KEY_SEEDED_SAMPLES] ?: false,
                lastSyncedEpochMs = prefs[KEY_LAST_SYNCED_MS],
                customPresetsJson = prefs[KEY_CUSTOM_PRESETS_JSON] ?: "",
            )
        }

    suspend fun getSnapshot(): UserPreferencesSnapshot =
        withContext(Dispatchers.IO) {
            preferencesFlow.first()
        }

    suspend fun setActiveDealId(dealId: String) {
        withContext(Dispatchers.IO) {
            store.edit { it[KEY_ACTIVE_DEAL_ID] = dealId }
        }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            store.edit { it[KEY_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            store.edit { it[KEY_DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun markSamplesSeeded() {
        withContext(Dispatchers.IO) {
            store.edit { it[KEY_SEEDED_SAMPLES] = true }
        }
    }

    suspend fun setLastSyncedEpochMs(epochMs: Long) {
        withContext(Dispatchers.IO) {
            store.edit { it[KEY_LAST_SYNCED_MS] = epochMs }
        }
    }

    suspend fun setCustomPresetsJson(json: String) {
        withContext(Dispatchers.IO) {
            store.edit { it[KEY_CUSTOM_PRESETS_JSON] = json }
        }
    }

    private companion object {
        val KEY_ACTIVE_DEAL_ID = stringPreferencesKey("active_deal_id")
        val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color_enabled")
        val KEY_DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val KEY_SEEDED_SAMPLES = booleanPreferencesKey("has_seeded_samples")
        val KEY_LAST_SYNCED_MS = longPreferencesKey("last_synced_epoch_ms")
        val KEY_CUSTOM_PRESETS_JSON = stringPreferencesKey("custom_presets_json")
    }
}
