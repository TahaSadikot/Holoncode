package com.example.restaurant_table_management.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.restaurant_table_management.model.MenuCategory

/** A dish on the menu. Room stores the [MenuCategory] enum as its name (TEXT). */
@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val price: Double,
    val category: MenuCategory
)
