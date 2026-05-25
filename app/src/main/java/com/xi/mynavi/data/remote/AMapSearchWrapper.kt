package com.xi.mynavi.data.remote

import android.content.Context
import com.amap.api.services.core.LatLonPoint
import com.amap.api.services.core.PoiItemV2
import com.amap.api.services.poisearch.PoiResultV2
import com.amap.api.services.poisearch.PoiSearchV2
import com.xi.mynavi.domain.model.NaviPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

data class SearchResult(
    val poiId: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val distance: Int,
    val category: String,
    val tel: String?
) {
    fun toNaviPoint(): NaviPoint = NaviPoint(
        latitude = latitude,
        longitude = longitude,
        name = name,
        address = address,
        poiId = poiId
    )
}

class AMapSearchWrapper(private val context: Context) {

    suspend fun searchPoi(
        keyword: String,
        city: String = "",
        category: String = "",
        page: Int = 1,
        nearbyLocation: LatLonPoint? = null
    ): Result<List<SearchResult>> = withContext(Dispatchers.IO) {
        suspendCancellableCoroutine { cont ->
            val query = PoiSearchV2.Query(keyword, category, city).apply {
                pageSize = 20
                pageNum = page
            }
            val search = PoiSearchV2(context, query)
            nearbyLocation?.let {
                search.bound = PoiSearchV2.SearchBound(it, 50000)
            }
            search.setOnPoiSearchListener(object : PoiSearchV2.OnPoiSearchListener {
                override fun onPoiSearched(result: PoiResultV2?, code: Int) {
                    if (code == 1000 && result != null) {
                        val results = result.pois.map { it.toSearchResult() }
                        cont.resume(Result.success(results))
                    } else {
                        cont.resume(Result.failure(Exception("Search failed: $code")))
                    }
                }

                override fun onPoiItemSearched(item: PoiItemV2?, code: Int) {}
            })
            search.searchPOIAsyn()
        }
    }

    suspend fun searchAlongRoute(
        keyword: String,
        routePoints: List<LatLonPoint>,
        category: String = "",
        range: Int = 1000
    ): Result<List<SearchResult>> = withContext(Dispatchers.IO) {
        suspendCancellableCoroutine { cont ->
            val query = PoiSearchV2.Query(keyword, category)
            val search = PoiSearchV2(context, query)
            search.bound = PoiSearchV2.SearchBound(routePoints, range, -1)
            search.setOnPoiSearchListener(object : PoiSearchV2.OnPoiSearchListener {
                override fun onPoiSearched(result: PoiResultV2?, code: Int) {
                    if (code == 1000 && result != null) {
                        cont.resume(Result.success(result.pois.map { it.toSearchResult() }))
                    } else {
                        cont.resume(Result.failure(Exception("Along-route search failed: $code")))
                    }
                }

                override fun onPoiItemSearched(item: PoiItemV2?, code: Int) {}
            })
            search.searchPOIAsyn()
        }
    }

    private fun PoiItemV2.toSearchResult(): SearchResult = SearchResult(
        poiId = poiId ?: "",
        name = title ?: "",
        address = snippet ?: "",
        latitude = latLonPoint?.latitude ?: 0.0,
        longitude = latLonPoint?.longitude ?: 0.0,
        distance = distance,
        category = typeDes ?: "",
        tel = tel
    )
}
