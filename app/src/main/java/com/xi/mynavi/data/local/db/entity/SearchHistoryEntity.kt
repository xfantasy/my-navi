package com.xi.mynavi.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val keyword: String,
    val poiName: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val poiId: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
