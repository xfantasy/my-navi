package com.xi.mynavi.ui.route

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amap.api.navi.AMapNavi
import com.amap.api.navi.AMapNaviListener
import com.amap.api.navi.model.*
import com.amap.api.services.core.LatLonPoint
import com.xi.mynavi.data.local.db.dao.VehicleDao
import com.xi.mynavi.data.remote.AMapLocationWrapper
import com.xi.mynavi.data.remote.AMapSearchWrapper
import com.xi.mynavi.data.remote.SearchResult
import com.xi.mynavi.domain.model.NaviMode
import com.xi.mynavi.domain.model.NaviPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RouteInfo(
    val routeId: Int,
    val distance: Int,
    val duration: Int,
    val tollCost: Int = 0,
    val trafficLights: Int = 0
)

@HiltViewModel
class RoutePlanViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val locationWrapper: AMapLocationWrapper,
    private val searchWrapper: AMapSearchWrapper,
    private val vehicleDao: VehicleDao
) : ViewModel() {

    private val aMapNavi: AMapNavi = AMapNavi.getInstance(context)

    private val _destination = MutableStateFlow<NaviPoint?>(null)
    val destination: StateFlow<NaviPoint?> = _destination.asStateFlow()

    private val _waypoints = MutableStateFlow<List<NaviPoint>>(emptyList())
    val waypoints: StateFlow<List<NaviPoint>> = _waypoints.asStateFlow()

    private val _naviMode = MutableStateFlow(NaviMode.DRIVING)
    val naviMode: StateFlow<NaviMode> = _naviMode.asStateFlow()

    private val _selectedRouteId = MutableStateFlow<Int?>(null)
    val selectedRouteId: StateFlow<Int?> = _selectedRouteId.asStateFlow()

    private val _routeCalculated = MutableSharedFlow<Boolean>()
    val routeCalculated: SharedFlow<Boolean> = _routeCalculated.asSharedFlow()

    private val _routeInfo = MutableStateFlow<RouteInfo?>(null)
    val routeInfo: StateFlow<RouteInfo?> = _routeInfo.asStateFlow()

    private val _error = MutableSharedFlow<String?>()
    val error: SharedFlow<String?> = _error.asSharedFlow()

    private val _alongRouteResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val alongRouteResults: StateFlow<List<SearchResult>> = _alongRouteResults.asStateFlow()

    init {
        aMapNavi.addAMapNaviListener(naviListener)
    }

    fun setDestination(point: NaviPoint) {
        _destination.value = point
        calculateRoute()
    }

    fun setNaviMode(mode: NaviMode) {
        _naviMode.value = mode
        calculateRoute()
    }

    fun addWaypoint(point: NaviPoint) {
        if (_naviMode.value == NaviMode.BICYCLE) {
            viewModelScope.launch { _error.emit("自行车/小路模式不支持途经点") }
            return
        }
        if (_waypoints.value.size >= 16) {
            viewModelScope.launch { _error.emit("最多支持16个途经点") }
            return
        }
        _waypoints.value = _waypoints.value + point
        calculateRoute()
    }

    fun removeWaypoint(index: Int) {
        _waypoints.value = _waypoints.value.toMutableList().apply { removeAt(index) }
        calculateRoute()
    }

    fun searchAlongRoute(keyword: String) {
        viewModelScope.launch {
            val dest = _destination.value ?: return@launch
            val loc = locationWrapper.location.value ?: return@launch
            val routePoints = listOf(
                LatLonPoint(loc.latitude, loc.longitude),
                LatLonPoint(dest.latitude, dest.longitude)
            )
            searchWrapper.searchAlongRoute(keyword, routePoints)
                .onSuccess { _alongRouteResults.value = it }
                .onFailure { _alongRouteResults.value = emptyList() }
        }
    }

    private fun calculateRoute() {
        val dest = _destination.value ?: return
        val loc = locationWrapper.location.value ?: return

        val start = NaviLatLng(loc.latitude, loc.longitude)
        val end = NaviLatLng(dest.latitude, dest.longitude)
        val vias = _waypoints.value.map { it.toNaviLatLng() }

        viewModelScope.launch {
            val vehicle = vehicleDao.get().first()
            if (vehicle != null && _naviMode.value != NaviMode.BICYCLE) {
                val carInfo = AMapCarInfo().apply {
                    carNumber = "${vehicle.plateProvince}${vehicle.plateNumber}"
                    carType = if (vehicle.vehicleType == 1) "1" else "0"
                }
                aMapNavi.setCarInfo(carInfo)
            }
        }

        when (_naviMode.value) {
            NaviMode.DRIVING -> {
                aMapNavi.calculateDriveRoute(
                    listOf(start), listOf(end), vias,
                    AMapNavi.DrivingDefault
                )
            }
            NaviMode.MOTORCYCLE -> {
                aMapNavi.calculateDriveRoute(
                    listOf(start), listOf(end), vias,
                    AMapNavi.DrivingShortDistance
                )
            }
            NaviMode.BICYCLE -> {
                aMapNavi.calculateRideRoute(start, end)
            }
        }
    }

    private val naviListener = object : AMapNaviListener {
        override fun onCalculateRouteSuccess(ids: IntArray) {
            if (ids.isNotEmpty()) {
                _selectedRouteId.value = ids[0]
                val path = aMapNavi.naviPaths[ids[0]]
                if (path != null) {
                    _routeInfo.value = RouteInfo(
                        routeId = ids[0],
                        distance = path.allLength,
                        duration = path.allTime,
                        tollCost = path.tollCost,
                        trafficLights = path.trafficLightNumber
                    )
                }
            }
            viewModelScope.launch { _routeCalculated.emit(true) }
        }

        override fun onCalculateRouteFailure(result: AMapCalcRouteResult) {
            viewModelScope.launch { _error.emit("路线规划失败: ${result.errorDescription}") }
        }

        override fun onInitNaviFailure() {}
        override fun onInitNaviSuccess() {}
        override fun onStartNavi(type: Int) {}
        override fun onTrafficStatusUpdate() {}
        override fun onLocationChange(location: AMapNaviLocation?) {}
        override fun onGetNavigationText(type: Int, text: String?) {}
        override fun onGetNavigationText(text: String?) {}
        override fun onEndEmulatorNavi() {}
        override fun onArriveDestination() {}
        override fun onReCalculateRouteForYaw() {}
        override fun onReCalculateRouteForTrafficJam() {}
        override fun onArrivedWayPoint(wayPointIndex: Int) {}
        override fun onGpsOpenStatus(enabled: Boolean) {}
        override fun onNaviInfoUpdate(info: NaviInfo?) {}
        override fun onNaviInfoUpdated(info: AMapNaviInfo?) {}
        override fun updateCameraInfo(cameras: Array<out AMapNaviCameraInfo>?) {}
        override fun updateIntervalCameraInfo(p0: AMapNaviCameraInfo?, p1: AMapNaviCameraInfo?, p2: Int) {}
        override fun onServiceAreaUpdate(p0: Array<out AMapServiceAreaInfo>?) {}
        override fun showCross(p0: AMapNaviCross?) {}
        override fun hideCross() {}
        override fun showModeCross(p0: AMapModelCross?) {}
        override fun hideModeCross() {}
        override fun showLaneInfo(p0: Array<out AMapLaneInfo>?, p1: ByteArray?, p2: ByteArray?) {}
        override fun showLaneInfo(p0: AMapLaneInfo?) {}
        override fun hideLaneInfo() {}
        override fun onCalculateRouteSuccess(p0: AMapCalcRouteResult?) {}
        override fun notifyParallelRoad(p0: Int) {}
        override fun OnUpdateTrafficFacility(p0: Array<out AMapNaviTrafficFacilityInfo>?) {}
        override fun updateAimlessModeStatistics(p0: AimLessModeStat?) {}
        override fun updateAimlessModeCongestionInfo(p0: AimLessModeCongestionInfo?) {}
        override fun onPlayRing(p0: Int) {}
        override fun onNaviRouteNotify(p0: AMapNaviRouteNotifyData?) {}
        override fun onGpsSignalWeak(p0: Boolean) {}
    }

    override fun onCleared() {
        aMapNavi.removeAMapNaviListener(naviListener)
        super.onCleared()
    }
}
