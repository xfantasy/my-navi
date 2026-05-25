package com.xi.mynavi.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amap.api.navi.AMapNavi
import com.amap.api.navi.model.NaviLatLng
import com.xi.mynavi.data.local.prefs.PreferencesManager
import com.xi.mynavi.domain.model.NaviMode
import com.xi.mynavi.domain.model.VoiceMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NaviViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _voiceMode = MutableStateFlow(VoiceMode.MINIMAL)
    val voiceMode: StateFlow<VoiceMode> = _voiceMode.asStateFlow()

    private val _satelliteEnabled = MutableStateFlow(false)
    val satelliteEnabled: StateFlow<Boolean> = _satelliteEnabled.asStateFlow()

    private val _isSmallRoadMode = MutableStateFlow(false)
    val isSmallRoadMode: StateFlow<Boolean> = _isSmallRoadMode.asStateFlow()

    private val _baseNaviMode = MutableStateFlow(NaviMode.DRIVING)
    val baseNaviMode: StateFlow<NaviMode> = _baseNaviMode.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesManager.preferences.first().let { prefs ->
                _voiceMode.value = prefs.voiceMode
                _satelliteEnabled.value = prefs.satelliteDuringNavi
            }
        }
    }

    fun setNaviMode(mode: NaviMode) {
        _baseNaviMode.value = mode
        _isSmallRoadMode.value = (mode == NaviMode.BICYCLE)
    }

    fun cycleVoiceMode() {
        val next = when (_voiceMode.value) {
            VoiceMode.SILENT -> VoiceMode.MINIMAL
            VoiceMode.MINIMAL -> VoiceMode.FULL
            VoiceMode.FULL -> VoiceMode.SILENT
        }
        _voiceMode.value = next
        viewModelScope.launch { preferencesManager.setVoiceMode(next) }
    }

    fun toggleSatellite() {
        val newValue = !_satelliteEnabled.value
        _satelliteEnabled.value = newValue
        viewModelScope.launch { preferencesManager.setSatelliteDuringNavi(newValue) }
    }

    fun toggleSmallRoadMode(aMapNavi: AMapNavi) {
        val entering = !_isSmallRoadMode.value
        _isSmallRoadMode.value = entering

        aMapNavi.stopNavi()
        val naviPath = aMapNavi.naviPath ?: return
        val currentCoord = naviPath.coordList?.lastOrNull() ?: return
        val endCoord = naviPath.endPoint ?: return

        val start = NaviLatLng(currentCoord.latitude, currentCoord.longitude)
        val end = NaviLatLng(endCoord.latitude, endCoord.longitude)

        if (entering) {
            aMapNavi.calculateRideRoute(start, end)
        } else {
            aMapNavi.calculateDriveRoute(
                listOf(start), listOf(end), emptyList(),
                AMapNavi.DrivingShortDistance
            )
        }
    }
}
