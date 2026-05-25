package com.xi.mynavi.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.xi.mynavi.databinding.FragmentSettingsBinding
import com.xi.mynavi.domain.model.NaviMode
import com.xi.mynavi.domain.model.VoiceMode
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SettingsViewModel by viewModels()

    private val provinces = listOf(
        "京", "津", "沪", "渝", "冀", "豫", "云", "辽", "黑", "湘",
        "皖", "鲁", "新", "苏", "浙", "赣", "鄂", "桂", "甘", "晋",
        "蒙", "陕", "吉", "闽", "贵", "粤", "川", "青", "藏", "琼", "宁"
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.spinnerProvince.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, provinces
        )

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        binding.btnSave.setOnClickListener { saveSettings() }

        binding.radioVoiceSilent.setOnClickListener { viewModel.setVoiceMode(VoiceMode.SILENT) }
        binding.radioVoiceMinimal.setOnClickListener { viewModel.setVoiceMode(VoiceMode.MINIMAL) }
        binding.radioVoiceFull.setOnClickListener { viewModel.setVoiceMode(VoiceMode.FULL) }

        binding.switchLaneLevel.setOnCheckedChangeListener { _, checked ->
            viewModel.setLaneLevel(checked)
        }
        binding.switchSatelliteNavi.setOnCheckedChangeListener { _, checked ->
            viewModel.setSatelliteNavi(checked)
        }

        observeState()
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.vehicle.collect { v ->
                        if (v != null) {
                            val idx = provinces.indexOf(v.plateProvince)
                            if (idx >= 0) binding.spinnerProvince.setSelection(idx)
                            binding.etPlateNumber.setText(v.plateNumber)
                            binding.radioVehicleCar.isChecked = v.vehicleType == 0
                            binding.radioVehicleMotorcycle.isChecked = v.vehicleType == 1
                        }
                    }
                }
                launch {
                    viewModel.preferences.collect { prefs ->
                        when (prefs.voiceMode) {
                            VoiceMode.SILENT -> binding.radioVoiceSilent.isChecked = true
                            VoiceMode.MINIMAL -> binding.radioVoiceMinimal.isChecked = true
                            VoiceMode.FULL -> binding.radioVoiceFull.isChecked = true
                        }
                        binding.switchLaneLevel.isChecked = prefs.laneLevelEnabled
                        binding.switchSatelliteNavi.isChecked = prefs.satelliteDuringNavi
                    }
                }
            }
        }
    }

    private fun saveSettings() {
        val province = provinces[binding.spinnerProvince.selectedItemPosition]
        val number = binding.etPlateNumber.text?.toString()?.trim()?.uppercase() ?: ""
        val vehicleType = if (binding.radioVehicleMotorcycle.isChecked) 1 else 0

        if (number.isNotBlank()) {
            viewModel.saveVehicle(province, number, vehicleType)
        }
    }

    override fun onDestroyView() { _binding = null; super.onDestroyView() }
}
