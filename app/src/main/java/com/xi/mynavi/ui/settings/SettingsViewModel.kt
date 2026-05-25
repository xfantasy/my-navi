package com.xi.mynavi.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xi.mynavi.data.local.db.dao.VehicleDao
import com.xi.mynavi.data.local.db.entity.VehicleEntity
import com.xi.mynavi.data.local.prefs.PreferencesManager
import com.xi.mynavi.data.local.prefs.UserPreferences
import com.xi.mynavi.domain.model.VoiceMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val vehicleDao: VehicleDao
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesManager.preferences
        .stateIn(viewModelScope, SharingStarted.Lazily, UserPreferences())

    val vehicle: StateFlow<VehicleEntity?> = vehicleDao.get()
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    fun setVoiceMode(mode: VoiceMode) {
        viewModelScope.launch { preferencesManager.setVoiceMode(mode) }
    }

    fun setLaneLevel(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setLaneLevelEnabled(enabled) }
    }

    fun setSatelliteNavi(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setSatelliteDuringNavi(enabled) }
    }

    fun saveVehicle(province: String, number: String, type: Int) {
        viewModelScope.launch {
            vehicleDao.save(VehicleEntity(
                plateProvince = province,
                plateNumber = number,
                vehicleType = type
            ))
        }
    }
}
