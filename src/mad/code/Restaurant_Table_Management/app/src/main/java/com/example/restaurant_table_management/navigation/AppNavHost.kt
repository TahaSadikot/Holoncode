package com.example.restaurant_table_management.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.restaurant_table_management.ui.screens.MenuDestination
import com.example.restaurant_table_management.ui.screens.OrderDestination
import com.example.restaurant_table_management.ui.screens.TablesDestination

@Composable
fun AppNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = TablesRoute,
        modifier = modifier
    ) {
        composable<TablesRoute> {
            TablesDestination(
                onOpenTable = { tableId -> navController.navigate(OrderRoute(tableId)) }
            )
        }
        composable<MenuRoute> {
            MenuDestination()
        }
        composable<OrderRoute> {
            OrderDestination(onBack = { navController.navigateUp() })
        }
    }
}