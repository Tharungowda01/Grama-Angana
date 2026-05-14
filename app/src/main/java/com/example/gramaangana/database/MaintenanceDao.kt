package com.example.gramaangana.database

import androidx.room.*
import com.example.gramaangana.models.MaintenanceItem

@Dao
interface MaintenanceDao {
    @Query("SELECT * FROM maintenance_items")
    suspend fun getAllItems(): List<MaintenanceItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: MaintenanceItem)

    @Update
    suspend fun updateItem(item: MaintenanceItem)
}
