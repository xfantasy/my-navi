package com.xi.mynavi.ui.navigation

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.amap.api.maps.AMap
import com.amap.api.navi.AMapNavi
import com.amap.api.navi.AMapNaviListener
import com.amap.api.navi.AMapNaviView
import com.amap.api.navi.AMapNaviViewListener
import com.amap.api.navi.enums.NaviType
import com.amap.api.navi.model.*
import com.xi.mynavi.R
import com.xi.mynavi.databinding.FragmentNaviBinding
import com.xi.mynavi.domain.model.NaviMode
import com.xi.mynavi.domain.model.VoiceMode
import com.xi.mynavi.service.NavigationForegroundService
import com.xi.mynavi.service.NaviVoiceFilter
import com.xi.mynavi.service.TtsManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NaviFragment : Fragment() {

    private var _binding: FragmentNaviBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NaviViewModel by viewModels()

    @Inject lateinit var ttsManager: TtsManager
    @Inject lateinit var voiceFilter: NaviVoiceFilter

    private lateinit var naviView: AMapNaviView
    private lateinit var aMapNavi: AMapNavi

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNaviBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        naviView = binding.naviView
        naviView.onCreate(savedInstanceState)
        aMapNavi = AMapNavi.getInstance(requireContext())

        val routeId = arguments?.getInt("route_id", -1) ?: -1
        val naviMode = arguments?.getString("navi_mode")?.let { NaviMode.valueOf(it) } ?: NaviMode.DRIVING
        viewModel.setNaviMode(naviMode)

        setupNaviView()
        setupButtons()
        observeState()
        startNavigation()
        startForegroundService()
    }

    private fun setupNaviView() {
        naviView.apply {
            setAMapNaviViewListener(naviViewListener)
            naviMapView?.map?.let { map ->
                if (viewModel.satelliteEnabled.value) {
                    map.mapType = AMap.MAP_TYPE_SATELLITE
                }
            }
        }
        aMapNavi.setUseInnerVoice(false)
        aMapNavi.addAMapNaviListener(naviListener)
        ttsManager.initialize()
    }

    private fun setupButtons() {
        binding.btnVoiceMode.setOnClickListener {
            viewModel.cycleVoiceMode()
            ttsManager.stop()
        }
        binding.btnSatellite.setOnClickListener {
            viewModel.toggleSatellite()
        }
        binding.btnSmallRoad.setOnClickListener {
            viewModel.toggleSmallRoadMode(aMapNavi)
        }
        binding.btnExit.setOnClickListener {
            stopNavigation()
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.voiceMode.collect { mode ->
                        val iconRes = when (mode) {
                            VoiceMode.SILENT -> R.drawable.ic_volume_off
                            VoiceMode.MINIMAL -> R.drawable.ic_volume_low
                            VoiceMode.FULL -> R.drawable.ic_volume_high
                        }
                        binding.btnVoiceMode.setImageResource(iconRes)
                    }
                }
                launch {
                    viewModel.satelliteEnabled.collect { enabled ->
                        naviView.naviMapView?.map?.mapType =
                            if (enabled) AMap.MAP_TYPE_SATELLITE else AMap.MAP_TYPE_NORMAL
                        binding.btnSatellite.isSelected = enabled
                    }
                }
                launch {
                    viewModel.isSmallRoadMode.collect { isSmallRoad ->
                        binding.btnSmallRoad.isSelected = isSmallRoad
                        binding.btnSmallRoad.visibility =
                            if (viewModel.baseNaviMode.value == NaviMode.MOTORCYCLE || isSmallRoad) View.VISIBLE
                            else View.GONE
                    }
                }
            }
        }
    }

    private fun startNavigation() {
        aMapNavi.startNavi(NaviType.GPS)
    }

    private fun stopNavigation() {
        aMapNavi.stopNavi()
        aMapNavi.removeAMapNaviListener(naviListener)
        ttsManager.shutdown()
        stopForegroundService()
        findNavController().popBackStack()
    }

    private fun startForegroundService() {
        val intent = Intent(requireContext(), NavigationForegroundService::class.java)
        requireContext().startForegroundService(intent)
    }

    private fun stopForegroundService() {
        val intent = Intent(requireContext(), NavigationForegroundService::class.java).apply {
            action = NavigationForegroundService.ACTION_STOP
        }
        requireContext().startService(intent)
    }

    private val naviListener = object : AMapNaviListener {
        override fun onGetNavigationText(text: String?) {
            text ?: return
            val mode = viewModel.voiceMode.value
            if (voiceFilter.shouldSpeak(text, mode)) {
                val simplified = voiceFilter.simplifyText(text, mode)
                ttsManager.speak(simplified)
            }
        }

        override fun onArriveDestination() {
            if (viewModel.voiceMode.value != VoiceMode.SILENT) {
                ttsManager.speak("到达目的地", interrupt = true)
            }
            stopNavigation()
        }

        override fun onArrivedWayPoint(wayPointIndex: Int) {
            if (viewModel.voiceMode.value != VoiceMode.SILENT) {
                ttsManager.speak("到达途经点")
            }
        }

        override fun onReCalculateRouteForYaw() {
            if (viewModel.voiceMode.value != VoiceMode.SILENT) {
                ttsManager.speak("正在重新规划路线")
            }
        }

        override fun onCalculateRouteSuccess(ids: IntArray) {}
        override fun onCalculateRouteFailure(result: AMapCalcRouteResult) {}
        override fun onInitNaviFailure() {}
        override fun onInitNaviSuccess() {}
        override fun onStartNavi(type: Int) {}
        override fun onTrafficStatusUpdate() {}
        override fun onLocationChange(location: AMapNaviLocation?) {}
        override fun onGetNavigationText(type: Int, text: String?) {}
        override fun onEndEmulatorNavi() {}
        override fun onReCalculateRouteForTrafficJam() {}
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

    private val naviViewListener = object : AMapNaviViewListener {
        override fun onNaviSetting() {}
        override fun onNaviCancel() { stopNavigation() }
        override fun onNaviBackClick(): Boolean { stopNavigation(); return true }
        override fun onNaviMapMode(mode: Int) {}
        override fun onNaviTurnClick() {}
        override fun onNextRoadClick() {}
        override fun onScanViewButtonClick() {}
        override fun onLockMap(isLock: Boolean) {}
        override fun onNaviViewLoaded() {
            naviView.naviMapView?.map?.showCrossImage(true)
        }
        override fun onMapTypeChanged(type: Int) {}
        override fun onNaviViewShowMode(p0: Int) {}
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
    }

    override fun onResume() { super.onResume(); naviView.onResume() }
    override fun onPause() { super.onPause(); naviView.onPause() }
    override fun onSaveInstanceState(outState: Bundle) { super.onSaveInstanceState(outState); naviView.onSaveInstanceState(outState) }
    override fun onDestroyView() { naviView.onDestroy(); _binding = null; super.onDestroyView() }
}
