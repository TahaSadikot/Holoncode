package com.example.restaurant_table_management.model

enum class MenuCategory(val label: String) {
    Starters("Starters"),
    Mains("Mains"),
    Sides("Sides"),
    Desserts("Desserts"),
    Drinks("Drinks")
}

data class RestaurantTable(
    val id: Int,
    val number: Int,
    val capacity: Int,
    val isOccupied: Boolean = false
)

data class MenuItem(
    val id: Int,
    val name: String,
    val price: Double,
    val category: MenuCategory
)

/** One row of a table's active order (name and price are snapshots). */
data class OrderLine(
    val menuItemId: Int,
    val name: String,
    val unitPrice: Double,
    val quantity: Int
) {
    val lineTotal: Double get() = unitPrice * quantity
}