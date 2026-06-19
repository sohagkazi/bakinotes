package com.bakitool.notes.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun BakiApp(
    viewModel: BakiViewModel = viewModel(),
    onLanguageChanged: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "customer_list") {
        composable("customer_list") {
            CustomerListScreen(
                viewModel = viewModel,
                onCustomerClick = { customerId ->
                    navController.navigate("customer_detail/$customerId")
                },
                onLanguageChanged = onLanguageChanged
            )
        }
        composable(
            route = "customer_detail/{customerId}",
            arguments = listOf(navArgument("customerId") { type = NavType.LongType })
        ) { backStackEntry ->
            val customerId = backStackEntry.arguments?.getLong("customerId") ?: 0L
            CustomerDetailScreen(
                customerId = customerId,
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
