package com.xi.mynavi.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicle_info")
data class VehicleEntity(
    @PrimaryKey val id: Int = 1,
    val plateProvince: String,
    val plateNumber: String,
    val vehicleType: Int = 0 // 0=car, 1=motorcycle
)
