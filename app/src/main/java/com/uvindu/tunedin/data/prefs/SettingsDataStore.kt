package com.uvindu.tunedin.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.uvindu.tunedin.domain.model.DspSettings
import com.uvindu.tunedin.domain.model.EnvironmentMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "tunedin_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val BYPASS = booleanPreferencesKey("dsp_bypass")
        val CROSSFEED_ENABLED = booleanPreferencesKey("dsp_crossfeed_enabled")
        val STEREO_WIDTH = floatPreferencesKey("dsp_stereo_width")
        val ENVIRONMENT_MODE = stringPreferencesKey("dsp_environment_mode")
        val LOUDNESS_COMP = booleanPreferencesKey("dsp_loudness_comp")
        val LEFT_TRIM_DB = floatPreferencesKey("dsp_left_trim_db")
        val RIGHT_TRIM_DB = floatPreferencesKey("dsp_right_trim_db")
        val ACTIVE_DEVICE_KEY = stringPreferencesKey("active_device_key")
    }

    val settings: Flow<DspSettings> = context.settingsDataStore.data.map { prefs ->
        val envName = prefs[Keys.ENVIRONMENT_MODE]
        val envMode = envName?.let { runCatching { EnvironmentMode.valueOf(it) }.getOrNull() }
            ?: EnvironmentMode.QUIET

        DspSettings(
            bypass = prefs[Keys.BYPASS] ?: false,
            crossfeedEnabled = prefs[Keys.CROSSFEED_ENABLED] ?: true,
            stereoWidth = prefs[Keys.STEREO_WIDTH] ?: 1.0f,
            environmentMode = envMode,
            loudnessCompEnabled = prefs[Keys.LOUDNESS_COMP] ?: false,
            leftTrimDb = prefs[Keys.LEFT_TRIM_DB] ?: 0.0f,
            rightTrimDb = prefs[Keys.RIGHT_TRIM_DB] ?: 0.0f,
        )
    }

    val activeDeviceKey: Flow<String?> = context.settingsDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_DEVICE_KEY]
    }

    suspend fun setBypass(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.BYPASS] = enabled }
    }

    suspend fun setCrossfeedEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.CROSSFEED_ENABLED] = enabled }
    }

    suspend fun setStereoWidth(width: Float) {
        context.settingsDataStore.edit { it[Keys.STEREO_WIDTH] = width.coerceIn(0.0f, 2.0f) }
    }

    suspend fun setEnvironmentMode(mode: EnvironmentMode) {
        context.settingsDataStore.edit { it[Keys.ENVIRONMENT_MODE] = mode.name }
    }

    suspend fun setLoudnessCompEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.LOUDNESS_COMP] = enabled }
    }

    suspend fun setChannelTrim(leftDb: Float, rightDb: Float) {
        context.settingsDataStore.edit {
            it[Keys.LEFT_TRIM_DB] = leftDb.coerceIn(-6.0f, 6.0f)
            it[Keys.RIGHT_TRIM_DB] = rightDb.coerceIn(-6.0f, 6.0f)
        }
    }

    suspend fun setActiveDeviceKey(deviceKey: String?) {
        context.settingsDataStore.edit { prefs ->
            if (deviceKey == null) {
                prefs.remove(Keys.ACTIVE_DEVICE_KEY)
            } else {
                prefs[Keys.ACTIVE_DEVICE_KEY] = deviceKey
            }
        }
    }
}
