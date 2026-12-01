package com.example.restaurant_table_management.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** One physical table on the floor. Table numbers are unique. */
@Entity(
    tableName = "restaurant_tables",
    indices = [Index(value = ["number"], unique = true)]
)
data class RestaurantTableEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val number: Int,
    val capacity: Int,
    val isOccupied: Boolean = false
)
