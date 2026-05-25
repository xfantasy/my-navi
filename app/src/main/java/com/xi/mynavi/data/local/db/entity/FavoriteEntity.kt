package com.xi.mynavi.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val poiId: String? = null,
    val category: String? = null,
    val iconType: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val note: String? = null
)
