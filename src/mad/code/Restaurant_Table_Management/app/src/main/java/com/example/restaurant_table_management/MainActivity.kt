package com.example.restaurant_table_management

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.restaurant_table_management.ui.RestaurantApp
import com.example.restaurant_table_management.ui.theme.Restaurant_Table_ManagementTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Restaurant_Table_ManagementTheme {
                RestaurantApp()
            }
        }
    }
}