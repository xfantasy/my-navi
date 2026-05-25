package com.xi.mynavi.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.xi.mynavi.data.local.db.dao.*
import com.xi.mynavi.data.local.db.entity.*

@Database(
    entities = [
        FavoriteEntity::class,
        SearchHistoryEntity::class,
        NaviHistoryEntity::class,
        VehicleEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun naviHistoryDao(): NaviHistoryDao
    abstract fun vehicleDao(): VehicleDao
}
