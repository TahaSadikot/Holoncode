package com.example.restaurant_table_management.data

import com.example.restaurant_table_management.model.MenuCategory
import com.example.restaurant_table_management.model.MenuItem
import com.example.restaurant_table_management.model.OrderLine
import com.example.restaurant_table_management.model.RestaurantTable

object SampleData {
    val tables = listOf(
        RestaurantTable(1, 1, 2),
        RestaurantTable(2, 2, 2, isOccupied = true),
        RestaurantTable(3, 3, 4),
        RestaurantTable(4, 4, 4),
        RestaurantTable(5, 5, 4, isOccupied = true),
        RestaurantTable(6, 6, 6),
        RestaurantTable(7, 7, 8),
        RestaurantTable(8, 8, 10)
    )

    val menu = listOf(
        MenuItem(1, "Paneer Tikka", 280.0, MenuCategory.Starters),
        MenuItem(2, "Crispy Corn", 220.0, MenuCategory.Starters),
        MenuItem(3, "Butter Chicken", 380.0, MenuCategory.Mains),
        MenuItem(4, "Dal Makhani", 320.0, MenuCategory.Mains),
        MenuItem(5, "Veg Biryani", 300.0, MenuCategory.Mains),
        MenuItem(6, "Garlic Naan", 60.0, MenuCategory.Sides),
        MenuItem(7, "Jeera Rice", 140.0, MenuCategory.Sides),
        MenuItem(8, "Gulab Jamun", 120.0, MenuCategory.Desserts),
        MenuItem(9, "Kulfi Falooda", 160.0, MenuCategory.Desserts),
        MenuItem(10, "Masala Chai", 50.0, MenuCategory.Drinks),
        MenuItem(11, "Fresh Lime Soda", 90.0, MenuCategory.Drinks)
    )

    /** tableId -> active order lines */
    val orders: Map<Int, List<OrderLine>> = mapOf(
        2 to listOf(
            OrderLine(3, "Butter Chicken", 380.0, 1),
            OrderLine(6, "Garlic Naan", 60.0, 2)
        ),
        5 to listOf(
            OrderLine(1, "Paneer Tikka", 280.0, 1),
            OrderLine(10, "Masala Chai", 50.0, 2)
        )
    )
}