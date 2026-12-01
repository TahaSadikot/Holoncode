package com.example.restaurant_table_management.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

@Serializable
object TablesRoute

@Serializable
object MenuRoute

@Serializable
data class OrderRoute(val tableId: Int)

data class BottomDestination<T : Any>(
    val label: String,
    val route: T,
    val icon: ImageVector
)

val bottomDestinations = listOf(
    BottomDestination("Tables", TablesRoute, Icons.Filled.TableRestaurant),
    BottomDestination("Menu", MenuRoute, Icons.Filled.RestaurantMenu)
)