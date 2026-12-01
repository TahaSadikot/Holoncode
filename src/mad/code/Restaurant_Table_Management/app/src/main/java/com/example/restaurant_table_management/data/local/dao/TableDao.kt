package com.example.restaurant_table_management.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.restaurant_table_management.data.local.entity.RestaurantTableEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TableDao {

    /** Emits the full floor plan again whenever any table row changes. */
    @Query("SELECT * FROM restaurant_tables ORDER BY number")
    fun observeAll(): Flow<List<RestaurantTableEntity>>

    /** Fails (unique index on number) if the table number already exists. */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(table: RestaurantTableEntity): Long

    @Query("UPDATE restaurant_tables SET isOccupied = :occupied WHERE id = :tableId")
    suspend fun setOccupied(tableId: Int, occupied: Boolean)
}
