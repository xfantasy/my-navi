package com.xi.mynavi.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "navi_history")
data class NaviHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val destinationName: String,
    val destinationLat: Double,
    val destinationLng: Double,
    val originName: String? = null,
    val originLat: Double? = null,
    val originLng: Double? = null,
    val naviMode: String,
    val distanceMeters: Int,
    val durationSeconds: Int,
    val startTime: Long,
    val endTime: Long? = null,
    val completed: Boolean = false
)
