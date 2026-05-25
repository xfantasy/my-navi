package com.xi.mynavi.domain.model

import android.os.Parcelable
import com.amap.api.navi.model.NaviLatLng
import com.amap.api.services.core.LatLonPoint
import kotlinx.parcelize.Parcelize

@Parcelize
data class NaviPoint(
    val latitude: Double,
    val longitude: Double,
    val name: String = "",
    val address: String = "",
    val poiId: String? = null
) : Parcelable {

    fun toNaviLatLng(): NaviLatLng = NaviLatLng(latitude, longitude)

    fun toLatLonPoint(): LatLonPoint = LatLonPoint(latitude, longitude)
}
