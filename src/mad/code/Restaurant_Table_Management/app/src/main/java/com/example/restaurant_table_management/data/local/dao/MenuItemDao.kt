package com.example.restaurant_table_management.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.restaurant_table_management.data.local.entity.MenuItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuItemDao {

    @Query("SELECT * FROM menu_items ORDER BY id")
    fun observeAll(): Flow<List<MenuItemEntity>>

    @Insert
    suspend fun insert(item: MenuItemEntity): Long

    @Query("DELETE FROM menu_items WHERE id = :id")
    suspend fun deleteById(id: Int)
}
