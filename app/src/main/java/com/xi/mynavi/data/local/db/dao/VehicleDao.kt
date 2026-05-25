package com.xi.mynavi.data.local.db.dao

import androidx.room.*
import com.xi.mynavi.data.local.db.entity.VehicleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {

    @Query("SELECT * FROM vehicle_info WHERE id = :id")
    fun get(id: Int = 1): Flow<VehicleEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(vehicle: VehicleEntity)

    @Query("DELETE FROM vehicle_info")
    suspend fun clear()
}
