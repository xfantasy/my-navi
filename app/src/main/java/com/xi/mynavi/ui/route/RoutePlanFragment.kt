package com.xi.mynavi.ui.route

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.amap.api.maps.AMap
import com.amap.api.maps.CameraUpdateFactory
import com.amap.api.maps.MapView
import com.amap.api.maps.model.*
import com.xi.mynavi.R
import com.xi.mynavi.databinding.FragmentRoutePlanBinding
import com.xi.mynavi.domain.model.NaviMode
import com.xi.mynavi.domain.model.NaviPoint
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RoutePlanFragment : Fragment() {

    private var _binding: FragmentRoutePlanBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RoutePlanViewModel by viewModels()

    private lateinit var mapView: MapView
    private lateinit var aMap: AMap

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRoutePlanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mapView = binding.mapViewRoute
        mapView.onCreate(savedInstanceState)
        aMap = mapView.map
        aMap.uiSettings.isZoomControlsEnabled = false

        val destination = arguments?.getParcelable<NaviPoint>("destination")
        if (destination != null) {
            viewModel.setDestination(destination)
        }

        setupButtons()
        observeState()
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener { findNavController().popBackStack() }

        binding.btnStartNavi.setOnClickListener {
            viewModel.selectedRouteId.value?.let { routeId ->
                findNavController().navigate(
                    R.id.action_route_to_navi,
                    Bundle().apply {
                        putInt("route_id", routeId)
                        putString("navi_mode", viewModel.naviMode.value.name)
                    }
                )
            } ?: Toast.makeText(requireContext(), "请先选择路线", Toast.LENGTH_SHORT).show()
        }

        binding.btnAddWaypoint.setOnClickListener {
            WaypointBottomSheet.show(childFragmentManager) { point ->
                viewModel.addWaypoint(point)
            }
        }

        binding.chipDriving.setOnClickListener { viewModel.setNaviMode(NaviMode.DRIVING) }
        binding.chipMotorcycle.setOnClickListener { viewModel.setNaviMode(NaviMode.MOTORCYCLE) }
        binding.chipSmallRoad.setOnClickListener { viewModel.setNaviMode(NaviMode.BICYCLE) }

        binding.btnSearchGas.setOnClickListener { viewModel.searchAlongRoute("加油站") }
        binding.btnSearchToilet.setOnClickListener { viewModel.searchAlongRoute("厕所") }
        binding.btnSearchFood.setOnClickListener { viewModel.searchAlongRoute("餐馆") }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.routeCalculated.collect { success ->
                        if (success) drawRouteOnMap()
                    }
                }
                launch {
                    viewModel.naviMode.collect { mode ->
                        binding.chipDriving.isChecked = mode == NaviMode.DRIVING
                        binding.chipMotorcycle.isChecked = mode == NaviMode.MOTORCYCLE
                        binding.chipSmallRoad.isChecked = mode == NaviMode.BICYCLE
                    }
                }
                launch {
                    viewModel.routeInfo.collect { info ->
                        if (info != null) {
                            binding.tvRouteInfo.text = "${info.distance / 1000}公里 · 约${info.duration / 60}分钟"
                            binding.tvRouteInfo.visibility = View.VISIBLE
                        }
                    }
                }
                launch {
                    viewModel.error.collect { msg ->
                        if (msg != null) Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun drawRouteOnMap() {
        // Route overlay is handled by AMapNavi route overlay utilities
        val dest = viewModel.destination.value ?: return
        val destLatLng = LatLng(dest.latitude, dest.longitude)
        aMap.clear()
        aMap.addMarker(
            MarkerOptions().position(destLatLng).title(dest.name)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
        )
        aMap.animateCamera(CameraUpdateFactory.newLatLngZoom(destLatLng, 13f))
    }

    override fun onResume() { super.onResume(); mapView.onResume() }
    override fun onPause() { super.onPause(); mapView.onPause() }
    override fun onSaveInstanceState(outState: Bundle) { super.onSaveInstanceState(outState); mapView.onSaveInstanceState(outState) }
    override fun onDestroyView() { mapView.onDestroy(); _binding = null; super.onDestroyView() }
}
