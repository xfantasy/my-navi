package com.xi.mynavi.data.local.db.dao

import androidx.room.*
import com.xi.mynavi.data.local.db.entity.NaviHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NaviHistoryDao {

    @Query("SELECT * FROM navi_history ORDER BY startTime DESC LIMIT 30")
    fun getRecent(): Flow<List<NaviHistoryEntity>>

    @Insert
    suspend fun insert(history: NaviHistoryEntity): Long

    @Update
    suspend fun update(history: NaviHistoryEntity)

    @Query("DELETE FROM navi_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM navi_history")
    suspend fun clearAll()
}
