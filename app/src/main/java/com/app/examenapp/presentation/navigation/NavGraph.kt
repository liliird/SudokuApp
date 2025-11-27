package com.app.examenapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.app.examenapp.presentation.screens.sudoku.SudokuViewModel
import com.app.examenapp.presentation.screens.sudoku.game.SudokuGameScreen
import com.app.examenapp.presentation.screens.sudoku.home.SudokuHomeScreen

sealed class Screen(
    val route: String,
) {
    object SudokuHome : Screen("sudoku_home")

    object SudokuGame : Screen("sudoku_game")
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun SudokuNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Screen.SudokuHome.route,
        route = "sudoku_graph",
        modifier = modifier,
    ) {
        composable(route = Screen.SudokuHome.route) { backStackEntry ->
            // ViewModel compartido en el scope del navGraph "sudoku_graph"
            val parentEntry =
                remember(backStackEntry) {
                    navController.getBackStackEntry("sudoku_graph")
                }
            val viewModel: SudokuViewModel = hiltViewModel(parentEntry)

            SudokuHomeScreen(
                viewModel = viewModel,
                onStartGame = {
                    navController.navigate(Screen.SudokuGame.route)
                },
            )
        }
        composable(route = Screen.SudokuGame.route) { backStackEntry ->
            val parentEntry =
                remember(backStackEntry) {
                    navController.getBackStackEntry("sudoku_graph")
                }
            val viewModel: SudokuViewModel = hiltViewModel(parentEntry)

            SudokuGameScreen(
                viewModel = viewModel,
            )
        }
    }
}
