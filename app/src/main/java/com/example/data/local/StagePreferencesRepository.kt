package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.stageDataStore: DataStore<Preferences> by preferencesDataStore(name = "stagecue_prefs")

class StagePreferencesRepository(context: Context) {
    private val dataStore = context.applicationContext.stageDataStore

    private object Keys {
        val MASTER_VOLUME = floatPreferencesKey("master_volume")
        val RTL_OVERRIDE_SET = booleanPreferencesKey("rtl_override_set")
        val RTL_OVERRIDE_VALUE = booleanPreferencesKey("rtl_override_value")
        val APP_LANGUAGE_CODE = stringPreferencesKey("app_language_code")
    }

    val masterVolume: Flow<Float> = dataStore.data.map { prefs ->
        (prefs[Keys.MASTER_VOLUME] ?: 0.80f).coerceIn(0f, 1f)
    }

    val rtlOverride: Flow<Boolean?> = dataStore.data.map { prefs ->
        if (prefs[Keys.RTL_OVERRIDE_SET] == true) {
            prefs[Keys.RTL_OVERRIDE_VALUE] ?: false
        } else {
            null
        }
    }

    val appLanguageCode: Flow<String?> = dataStore.data.map { prefs ->
        prefs[Keys.APP_LANGUAGE_CODE]
    }

    suspend fun setMasterVolume(volume: Float) {
        dataStore.edit { prefs ->
            prefs[Keys.MASTER_VOLUME] = volume.coerceIn(0f, 1f)
        }
    }

    suspend fun setRtlOverride(isRtl: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.RTL_OVERRIDE_SET] = true
            prefs[Keys.RTL_OVERRIDE_VALUE] = isRtl
        }
    }

    suspend fun setAppLanguage(code: String, isRtl: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE_CODE] = code
            prefs[Keys.RTL_OVERRIDE_SET] = true
            prefs[Keys.RTL_OVERRIDE_VALUE] = isRtl
        }
    }
}
