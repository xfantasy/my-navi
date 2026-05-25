package com.xi.mynavi.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.xi.mynavi.domain.model.NaviMode
import com.xi.mynavi.domain.model.VoiceMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class UserPreferences(
    val voiceMode: VoiceMode = VoiceMode.MINIMAL,
    val mapType: Int = 1, // AMap.MAP_TYPE_NORMAL
    val laneLevelEnabled: Boolean = true,
    val defaultNaviMode: NaviMode = NaviMode.DRIVING,
    val showTraffic: Boolean = true,
    val satelliteDuringNavi: Boolean = false
)

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val VOICE_MODE = stringPreferencesKey("voice_mode")
        val MAP_TYPE = intPreferencesKey("map_type")
        val LANE_LEVEL = booleanPreferencesKey("lane_level")
        val DEFAULT_NAVI_MODE = stringPreferencesKey("default_navi_mode")
        val SHOW_TRAFFIC = booleanPreferencesKey("show_traffic")
        val SATELLITE_NAVI = booleanPreferencesKey("satellite_navi")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            voiceMode = prefs[Keys.VOICE_MODE]?.let { VoiceMode.valueOf(it) } ?: VoiceMode.MINIMAL,
            mapType = prefs[Keys.MAP_TYPE] ?: 1,
            laneLevelEnabled = prefs[Keys.LANE_LEVEL] ?: true,
            defaultNaviMode = prefs[Keys.DEFAULT_NAVI_MODE]?.let { NaviMode.valueOf(it) } ?: NaviMode.DRIVING,
            showTraffic = prefs[Keys.SHOW_TRAFFIC] ?: true,
            satelliteDuringNavi = prefs[Keys.SATELLITE_NAVI] ?: false
        )
    }

    suspend fun setVoiceMode(mode: VoiceMode) {
        context.dataStore.edit { it[Keys.VOICE_MODE] = mode.name }
    }

    suspend fun setMapType(type: Int) {
        context.dataStore.edit { it[Keys.MAP_TYPE] = type }
    }

    suspend fun setLaneLevelEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LANE_LEVEL] = enabled }
    }

    suspend fun setDefaultNaviMode(mode: NaviMode) {
        context.dataStore.edit { it[Keys.DEFAULT_NAVI_MODE] = mode.name }
    }

    suspend fun setShowTraffic(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TRAFFIC] = show }
    }

    suspend fun setSatelliteDuringNavi(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SATELLITE_NAVI] = enabled }
    }
}
