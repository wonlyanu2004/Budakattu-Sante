package com.example.budakattu_sante

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.budakattu_sante.ui.theme.BudakattuSanteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BudakattuSanteTheme {
                // 1. Create the NavController
                val navController = rememberNavController()

                // 2. Set up the NavHost with routes
                NavHost(
                    navController = navController,
                    startDestination = "login"
                ) {
                    // Login Screen
                    composable("login") {
                        LoginScreen(navController = navController)
                    }

                    // Seller Dashboard
                    composable("seller_dashboard") {
                        SellerDashboard()
                    }

                    // Buyer Dashboard / Catalog
                    composable("catalog_screen") {
                        BuyerDashboard()
                    }
                }
            }
        }
    }
}