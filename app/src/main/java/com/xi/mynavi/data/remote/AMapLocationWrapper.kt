package com.xi.mynavi.data.remote

import android.content.Context
import com.amap.api.location.AMapLocation
import com.amap.api.location.AMapLocationClient
import com.amap.api.location.AMapLocationClientOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class AMapLocationWrapper(private val context: Context) {

    private var client: AMapLocationClient? = null
    private val _location = MutableStateFlow<AMapLocation?>(null)
    val location: StateFlow<AMapLocation?> = _location.asStateFlow()

    fun startContinuousLocation() {
        if (client != null) return
        AMapLocationClient.updatePrivacyShow(context, true, true)
        AMapLocationClient.updatePrivacyAgree(context, true)
        client = AMapLocationClient(context).apply {
            setLocationOption(AMapLocationClientOption().apply {
                locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy
                interval = 2000
                isNeedAddress = true
            })
            setLocationListener { loc ->
                if (loc.errorCode == 0) {
                    _location.value = loc
                }
            }
            startLocation()
        }
    }

    fun stopLocation() {
        client?.stopLocation()
        client?.onDestroy()
        client = null
    }

    suspend fun getSingleLocation(): AMapLocation? = suspendCancellableCoroutine { cont ->
        AMapLocationClient.updatePrivacyShow(context, true, true)
        AMapLocationClient.updatePrivacyAgree(context, true)
        val singleClient = AMapLocationClient(context).apply {
            setLocationOption(AMapLocationClientOption().apply {
                locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy
                isOnceLocation = true
            })
            setLocationListener { loc ->
                cont.resume(if (loc.errorCode == 0) loc else null)
            }
            startLocation()
        }
        cont.invokeOnCancellation { singleClient.onDestroy() }
    }
}
