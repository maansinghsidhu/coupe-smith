package com.northfield.coupesmith.data.prefs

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

private val Context.coupesmithPrefs: DataStore<Preferences> by preferencesDataStore(name = "coupesmith_prefs")

data class UserPreferences(
    val useDynamicColor: Boolean = false,
    val preferOzUnits: Boolean = false,
    val proPreviewEnabled: Boolean = false,
    val lastSyncEpochMs: Long = 0L,
    val selectedSpecId: String = "spec_daiquiri",
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val PREFER_OZ_UNITS = booleanPreferencesKey("prefer_oz_units")
        val PRO_PREVIEW_ENABLED = booleanPreferencesKey("pro_preview_enabled")
        val LAST_SYNC_EPOCH_MS = longPreferencesKey("last_sync_epoch_ms")
        val SELECTED_SPEC_ID = stringPreferencesKey("selected_spec_id")
    }

    val preferencesFlow: Flow<UserPreferences> = context.coupesmithPrefs.data.map { prefs ->
        UserPreferences(
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            preferOzUnits = prefs[Keys.PREFER_OZ_UNITS] ?: false,
            proPreviewEnabled = prefs[Keys.PRO_PREVIEW_ENABLED] ?: false,
            lastSyncEpochMs = prefs[Keys.LAST_SYNC_EPOCH_MS] ?: 0L,
            selectedSpecId = prefs[Keys.SELECTED_SPEC_ID] ?: "spec_daiquiri",
        )
    }

    suspend fun getSnapshot(): UserPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.coupesmithPrefs.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setPreferOzUnits(preferOz: Boolean) {
        withContext(Dispatchers.IO) {
            context.coupesmithPrefs.edit { it[Keys.PREFER_OZ_UNITS] = preferOz }
        }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.coupesmithPrefs.edit { it[Keys.PRO_PREVIEW_ENABLED] = enabled }
        }
    }

    suspend fun setLastSyncEpochMs(epochMs: Long) {
        withContext(Dispatchers.IO) {
            context.coupesmithPrefs.edit { it[Keys.LAST_SYNC_EPOCH_MS] = epochMs }
        }
    }

    suspend fun setSelectedSpecId(specId: String) {
        withContext(Dispatchers.IO) {
            context.coupesmithPrefs.edit { it[Keys.SELECTED_SPEC_ID] = specId }
        }
    }
}
