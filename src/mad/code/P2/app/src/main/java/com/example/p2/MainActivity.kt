package com.example.p2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.p2.models.UserProfile
import com.example.p2.screens.Menu
import com.example.p2.screens.P1
import com.example.p2.screens.P2
import com.example.p2.screens.P3
import com.example.p2.screens.P3_Display
import com.example.p2.screens.P4
import com.example.p2.screens.PassbookScreen
import com.example.p2.ui.theme.P2Theme

@kotlinx.serialization.Serializable object MenuRoute
@kotlinx.serialization.Serializable object P1Route
@kotlinx.serialization.Serializable object P2Route
@kotlinx.serialization.Serializable object P3FormRoute
@kotlinx.serialization.Serializable object P4Route
@kotlinx.serialization.Serializable object PassbookRoute

@kotlinx.serialization.Serializable data class P3DisplayRoute(val name: String, val email: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            P2Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = MenuRoute,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable<MenuRoute> { Menu(navController = navController) }
                        composable<P1Route> { P1(navController = navController) }
                        composable<P2Route> { P2(navController = navController) }
                        composable<P3FormRoute> { P3(navController = navController) }
                        composable<P3DisplayRoute> { backStackEntry ->
                            val route = backStackEntry.toRoute<P3DisplayRoute>()
                            P3_Display(
                                navController = navController,
                                profile = UserProfile(name = route.name, email = route.email)
                            )
                        }
                        composable<P4Route> { P4(navController = navController) }
                        composable<PassbookRoute> { PassbookScreen(navController = navController) }
                    }
                }
            }
        }
    }
}