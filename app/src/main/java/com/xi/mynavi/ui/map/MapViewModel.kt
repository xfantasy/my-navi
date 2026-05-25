package com.xi.mynavi.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amap.api.location.AMapLocation
import com.amap.api.maps.AMap
import com.xi.mynavi.data.local.db.dao.FavoriteDao
import com.xi.mynavi.data.local.prefs.PreferencesManager
import com.xi.mynavi.data.remote.AMapLocationWrapper
import com.xi.mynavi.domain.model.NaviPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val locationWrapper: AMapLocationWrapper,
    private val favoriteDao: FavoriteDao
) : ViewModel() {

    private val _trafficEnabled = MutableStateFlow(true)
    val trafficEnabled: StateFlow<Boolean> = _trafficEnabled.asStateFlow()

    private val _mapType = MutableStateFlow(AMap.MAP_TYPE_NORMAL)
    val mapType: StateFlow<Int> = _mapType.asStateFlow()

    val currentLocation: StateFlow<AMapLocation?> = locationWrapper.location

    val favorites: StateFlow<List<NaviPoint>> = favoriteDao.getAll()
        .map { entities ->
            entities.map { e ->
                NaviPoint(
                    latitude = e.latitude,
                    longitude = e.longitude,
                    name = e.name,
                    address = e.address,
                    poiId = e.poiId
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        viewModelScope.launch {
            preferencesManager.preferences.collect { prefs ->
                _trafficEnabled.value = prefs.showTraffic
                _mapType.value = prefs.mapType
            }
        }
        locationWrapper.startContinuousLocation()
    }

    fun toggleTraffic() {
        val newValue = !_trafficEnabled.value
        _trafficEnabled.value = newValue
        viewModelScope.launch { preferencesManager.setShowTraffic(newValue) }
    }

    fun toggleMapType() {
        val newType = if (_mapType.value == AMap.MAP_TYPE_NORMAL) {
            AMap.MAP_TYPE_SATELLITE
        } else {
            AMap.MAP_TYPE_NORMAL
        }
        _mapType.value = newType
        viewModelScope.launch { preferencesManager.setMapType(newType) }
    }

    override fun onCleared() {
        locationWrapper.stopLocation()
        super.onCleared()
    }
}
