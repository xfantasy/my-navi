package com.xi.mynavi.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.xi.mynavi.R
import com.xi.mynavi.databinding.FragmentSearchBinding
import com.xi.mynavi.domain.model.NaviPoint
import com.xi.mynavi.ui.search.adapter.FavoritesListAdapter
import com.xi.mynavi.ui.search.adapter.SearchHistoryAdapter
import com.xi.mynavi.ui.search.adapter.SearchResultAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SearchViewModel by viewModels()

    private lateinit var resultAdapter: SearchResultAdapter
    private lateinit var historyAdapter: SearchHistoryAdapter
    private lateinit var favoritesAdapter: FavoritesListAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapters()
        setupSearchInput()
        observeState()
        handleAutoQuery()
    }

    private fun setupAdapters() {
        resultAdapter = SearchResultAdapter { result ->
            viewModel.saveToHistory(result)
            navigateToMap(result.toNaviPoint())
        }
        historyAdapter = SearchHistoryAdapter(
            onClick = { history ->
                if (history.latitude != null && history.longitude != null) {
                    navigateToMap(NaviPoint(history.latitude, history.longitude, history.poiName ?: history.keyword))
                } else {
                    binding.etSearch.setText(history.keyword)
                    viewModel.search(history.keyword)
                }
            },
            onDelete = { viewModel.deleteHistory(it.id) }
        )
        favoritesAdapter = FavoritesListAdapter { fav ->
            navigateToMap(NaviPoint(fav.latitude, fav.longitude, fav.name, fav.address, fav.poiId))
        }

        binding.rvResults.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFavorites.layoutManager = LinearLayoutManager(requireContext())
        binding.rvResults.adapter = resultAdapter
        binding.rvHistory.adapter = historyAdapter
        binding.rvFavorites.adapter = favoritesAdapter
    }

    private fun setupSearchInput() {
        binding.etSearch.doAfterTextChanged { text ->
            val query = text?.toString()?.trim() ?: ""
            if (query.length >= 2) {
                viewModel.search(query)
            } else {
                viewModel.clearResults()
            }
            updateVisibility(query.isNotEmpty())
        }
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val query = binding.etSearch.text?.toString()?.trim() ?: ""
                if (query.isNotEmpty()) viewModel.search(query)
                true
            } else false
        }
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }
        binding.btnClear.setOnClickListener {
            binding.etSearch.text?.clear()
            viewModel.clearResults()
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.searchResults.collect { resultAdapter.submitList(it) } }
                launch { viewModel.searchHistory.collect { historyAdapter.submitList(it) } }
                launch { viewModel.favorites.collect { favoritesAdapter.submitList(it) } }
                launch { viewModel.isLoading.collect { binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE } }
            }
        }
    }

    private fun handleAutoQuery() {
        val autoQuery = arguments?.getString("auto_query")
        if (!autoQuery.isNullOrBlank()) {
            binding.etSearch.setText(autoQuery)
            viewModel.search(autoQuery)
        }
    }

    private fun updateVisibility(hasQuery: Boolean) {
        binding.rvResults.visibility = if (hasQuery) View.VISIBLE else View.GONE
        binding.layoutDefaultContent.visibility = if (hasQuery) View.GONE else View.VISIBLE
        binding.btnClear.visibility = if (hasQuery) View.VISIBLE else View.GONE
    }

    private fun navigateToMap(point: NaviPoint) {
        findNavController().navigate(
            R.id.action_search_to_map,
            Bundle().apply { putParcelable("target_point", point) }
        )
    }

    override fun onDestroyView() { _binding = null; super.onDestroyView() }
}
