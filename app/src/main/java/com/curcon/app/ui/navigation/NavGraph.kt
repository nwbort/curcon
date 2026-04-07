package com.curcon.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.curcon.app.ui.screens.AddEditPairScreen
import com.curcon.app.ui.screens.ConvertScreen
import com.curcon.app.ui.screens.HomeScreen
import com.curcon.app.viewmodel.CurrencyViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: CurrencyViewModel
) {
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onAddClick = { navController.navigate("add") },
                onPairClick = { id -> navController.navigate("convert/$id") },
                onEditClick = { id -> navController.navigate("edit/$id") }
            )
        }
        composable("add") {
            AddEditPairScreen(
                viewModel = viewModel,
                onDone = { navController.popBackStack() }
            )
        }
        composable(
            "edit/{pairId}",
            arguments = listOf(navArgument("pairId") { type = NavType.LongType })
        ) { backStackEntry ->
            val pairId = backStackEntry.arguments?.getLong("pairId") ?: return@composable
            AddEditPairScreen(
                viewModel = viewModel,
                pairId = pairId,
                onDone = { navController.popBackStack() }
            )
        }
        composable(
            "convert/{pairId}",
            arguments = listOf(navArgument("pairId") { type = NavType.LongType })
        ) { backStackEntry ->
            val pairId = backStackEntry.arguments?.getLong("pairId") ?: return@composable
            ConvertScreen(
                viewModel = viewModel,
                pairId = pairId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
