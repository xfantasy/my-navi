package com.xi.mynavi.ui.route

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.xi.mynavi.data.remote.AMapSearchWrapper
import com.xi.mynavi.data.remote.SearchResult
import com.xi.mynavi.databinding.BottomSheetWaypointBinding
import com.xi.mynavi.domain.model.NaviPoint
import com.xi.mynavi.ui.search.adapter.SearchResultAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class WaypointBottomSheet : BottomSheetDialogFragment() {

    @Inject lateinit var searchWrapper: AMapSearchWrapper

    private var _binding: BottomSheetWaypointBinding? = null
    private val binding get() = _binding!!
    private var onPointSelected: ((NaviPoint) -> Unit)? = null
    private lateinit var adapter: SearchResultAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = BottomSheetWaypointBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = SearchResultAdapter { result ->
            onPointSelected?.invoke(result.toNaviPoint())
            dismiss()
        }
        binding.rvResults.layoutManager = LinearLayoutManager(requireContext())
        binding.rvResults.adapter = adapter

        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(binding.etSearch.text?.toString() ?: "")
                true
            } else false
        }
    }

    private fun performSearch(keyword: String) {
        if (keyword.isBlank()) return
        CoroutineScope(Dispatchers.Main).launch {
            searchWrapper.searchPoi(keyword)
                .onSuccess { adapter.submitList(it) }
        }
    }

    override fun onDestroyView() { _binding = null; super.onDestroyView() }

    companion object {
        fun show(fragmentManager: FragmentManager, onSelected: (NaviPoint) -> Unit) {
            val sheet = WaypointBottomSheet().apply {
                onPointSelected = onSelected
            }
            sheet.show(fragmentManager, "waypoint")
        }
    }
}
