package com.xi.mynavi.ui.map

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
import com.amap.api.maps.CameraUpdateFactory
import com.amap.api.maps.MapView
import com.amap.api.maps.model.*
import com.xi.mynavi.R
import com.xi.mynavi.databinding.FragmentMapBinding
import com.xi.mynavi.domain.model.NaviPoint
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MapFragment : Fragment() {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MapViewModel by viewModels()

    private lateinit var mapView: MapView
    private lateinit var aMap: AMap
    private val favoriteMarkers = mutableListOf<Marker>()
    private var targetMarker: Marker? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mapView = binding.mapView
        mapView.onCreate(savedInstanceState)
        aMap = mapView.map

        setupMap()
        setupButtons()
        observeState()
        handleArguments()
    }

    private fun setupMap() {
        aMap.apply {
            uiSettings.apply {
                isCompassEnabled = true
                isMyLocationButtonEnabled = false
                isZoomControlsEnabled = false
                isRotateGesturesEnabled = true
                isTiltGesturesEnabled = true
                isScaleControlsEnabled = true
            }
            myLocationStyle = MyLocationStyle().apply {
                myLocationType(MyLocationStyle.LOCATION_TYPE_LOCATION_ROTATE_NO_CENTER)
                interval(2000)
            }
            isMyLocationEnabled = true
            setOnMarkerClickListener { marker ->
                marker.showInfoWindow()
                true
            }
            setOnInfoWindowClickListener { marker ->
                val point = marker.`object` as? NaviPoint ?: return@setOnInfoWindowClickListener
                navigateToRoutePlan(point)
            }
        }
    }

    private fun setupButtons() {
        binding.btnSearch.setOnClickListener {
            findNavController().navigate(R.id.action_map_to_search)
        }
        binding.btnMyLocation.setOnClickListener {
            viewModel.currentLocation.value?.let { loc ->
                aMap.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        LatLng(loc.latitude, loc.longitude), 16f
                    )
                )
            }
        }
        binding.btnNorth.setOnClickListener {
            aMap.animateCamera(CameraUpdateFactory.changeBearing(0f))
        }
        binding.btnTraffic.setOnClickListener {
            viewModel.toggleTraffic()
        }
        binding.btnMapType.setOnClickListener {
            viewModel.toggleMapType()
        }
        binding.btnSettings.setOnClickListener {
            findNavController().navigate(R.id.action_map_to_settings)
        }
        binding.btnFavorites.setOnClickListener {
            findNavController().navigate(R.id.action_map_to_favorites)
        }
        binding.fabNavigate.setOnClickListener {
            val point = targetMarker?.`object` as? NaviPoint ?: return@setOnClickListener
            navigateToRoutePlan(point)
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.trafficEnabled.collect { enabled ->
                        aMap.isTrafficEnabled = enabled
                        binding.btnTraffic.isSelected = enabled
                    }
                }
                launch {
                    viewModel.mapType.collect { type ->
                        aMap.mapType = type
                        binding.btnMapType.isSelected = (type == AMap.MAP_TYPE_SATELLITE)
                    }
                }
                launch {
                    viewModel.favorites.collect { favorites ->
                        displayFavorites(favorites)
                    }
                }
            }
        }
    }

    private fun handleArguments() {
        val targetPoint = arguments?.getParcelable<NaviPoint>("target_point")
        if (targetPoint != null) {
            showTargetPoint(targetPoint)
        }
    }

    private fun showTargetPoint(point: NaviPoint) {
        targetMarker?.remove()
        val latLng = LatLng(point.latitude, point.longitude)
        targetMarker = aMap.addMarker(
            MarkerOptions()
                .position(latLng)
                .title(point.name)
                .snippet(point.address)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
        )
        targetMarker?.`object` = point
        targetMarker?.showInfoWindow()
        aMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f))
        binding.fabNavigate.visibility = View.VISIBLE
    }

    private fun displayFavorites(favorites: List<NaviPoint>) {
        favoriteMarkers.forEach { it.remove() }
        favoriteMarkers.clear()
        favorites.forEach { fav ->
            val marker = aMap.addMarker(
                MarkerOptions()
                    .position(LatLng(fav.latitude, fav.longitude))
                    .title(fav.name)
                    .snippet(fav.address)
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE))
            )
            marker.`object` = fav
            favoriteMarkers.add(marker)
        }
    }

    private fun navigateToRoutePlan(destination: NaviPoint) {
        findNavController().navigate(
            R.id.action_map_to_route,
            Bundle().apply { putParcelable("destination", destination) }
        )
    }

    override fun onResume() { super.onResume(); mapView.onResume() }
    override fun onPause() { super.onPause(); mapView.onPause() }
    override fun onSaveInstanceState(outState: Bundle) { super.onSaveInstanceState(outState); mapView.onSaveInstanceState(outState) }
    override fun onDestroyView() { mapView.onDestroy(); _binding = null; super.onDestroyView() }
}
