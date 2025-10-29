package com.prabal.foodcartpos.screens

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

sealed class Screen(val route: String) {
    object Pos:Screen("pos")
    object SalesScreen : Screen("sales_summary")
    object ReportScreen : Screen("report")


}


@Composable
fun NavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Screen.Pos.route) {
        composable(route = Screen.Pos.route) {
            PosScreen(navController = navController)
        }

        composable(Screen.SalesScreen.route) {
            val savedStateHandle = navController.previousBackStackEntry?.savedStateHandle
            val orderJson = savedStateHandle?.get<String>("orderJson") ?: ""
            SalesScreen(navController = navController, orderJson = orderJson)
        }

        composable(Screen.ReportScreen.route) {
            ReportsScreen(
                navController = navController,
            )
        }
    }
    }