package com.xi.mynavi.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amap.api.services.core.LatLonPoint
import com.xi.mynavi.data.local.db.dao.FavoriteDao
import com.xi.mynavi.data.local.db.dao.SearchHistoryDao
import com.xi.mynavi.data.local.db.entity.FavoriteEntity
import com.xi.mynavi.data.local.db.entity.SearchHistoryEntity
import com.xi.mynavi.data.remote.AMapLocationWrapper
import com.xi.mynavi.data.remote.AMapSearchWrapper
import com.xi.mynavi.data.remote.SearchResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchWrapper: AMapSearchWrapper,
    private val searchHistoryDao: SearchHistoryDao,
    private val favoriteDao: FavoriteDao,
    private val locationWrapper: AMapLocationWrapper
) : ViewModel() {

    private val _searchResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val searchResults: StateFlow<List<SearchResult>> = _searchResults.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = searchHistoryDao.getRecent()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val favorites: StateFlow<List<FavoriteEntity>> = favoriteDao.getAll()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private var searchJob: Job? = null

    fun search(keyword: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300) // debounce
            _isLoading.value = true
            val location = locationWrapper.location.value?.let {
                LatLonPoint(it.latitude, it.longitude)
            }
            searchWrapper.searchPoi(keyword, nearbyLocation = location)
                .onSuccess { _searchResults.value = it }
                .onFailure { _searchResults.value = emptyList() }
            _isLoading.value = false
        }
    }

    fun clearResults() {
        searchJob?.cancel()
        _searchResults.value = emptyList()
    }

    fun saveToHistory(result: SearchResult) {
        viewModelScope.launch {
            searchHistoryDao.insert(
                SearchHistoryEntity(
                    keyword = result.name,
                    poiName = result.name,
                    latitude = result.latitude,
                    longitude = result.longitude,
                    poiId = result.poiId
                )
            )
            searchHistoryDao.trimOld()
        }
    }

    fun deleteHistory(id: Long) {
        viewModelScope.launch { searchHistoryDao.deleteById(id) }
    }
}
