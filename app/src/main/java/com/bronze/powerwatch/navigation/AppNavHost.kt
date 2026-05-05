package com.bronze.powerwatch.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bronze.powerwatch.ui.screens.auth.LoginScreen
import com.bronze.powerwatch.ui.screens.auth.RegisterScreen
import com.bronze.powerwatch.ui.screens.auth.SplashScreen
import com.bronze.powerwatch.ui.screens.dashboard.DashboardScreen
import com.bronze.powerwatch.ui.screens.meter.AddMeterScreen


import com.bronze.powerwatch.ui.screens.token.PayTokenScreen
import com.bronze.powerwatch.ui.screens.token.TokenHistoryScreen
import com.example.yourapp.ui.screens.ProfileScreen

@Composable
fun PowerWatchNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ROUTE_SPLASH
    ) {
        // Splash
        composable(ROUTE_SPLASH) {
            SplashScreen(navController)
        }

        // Auth
        composable(ROUTE_LOGIN) {
            LoginScreen(navController)
        }
        composable(ROUTE_REGISTER) {
            RegisterScreen(navController)
        }

        // Main
        composable(ROUTE_DASHBOARD) {
            DashboardScreen(navController)
        }

        // Meters
        composable(ROUTE_ADD_METER) {
            AddMeterScreen(navController)
        }


        // Token purchase
        composable(ROUTE_PAY_TOKEN) {
            PayTokenScreen(navController)
        }

        // Token history per meter
        composable(
            route = ROUTE_HISTORY,
            arguments = listOf(navArgument("meterNumber") { type = NavType.StringType })
        ) { backStackEntry ->
            val meterNumber = backStackEntry.arguments?.getString("meterNumber") ?: ""
            TokenHistoryScreen(navController = navController, meterNumber = meterNumber)
        }

        // Profile / CRUD
        composable(ROUTE_PROFILE) {
            ProfileScreen()
        }
    }
}