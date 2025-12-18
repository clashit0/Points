package com.abhinav.points

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.abhinav.points.presentation.AddPlayerScreen
import com.abhinav.points.presentation.LoserScreen
import com.abhinav.points.presentation.PlayerListScreen

@Composable
fun AppNavigation(viewModel: PlayerViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "playerList"
    ) {
        composable("playerList") {
            PlayerListScreen(
                viewModel = viewModel,
                navController = navController
            )
        }
        composable("addPlayer") {
            AddPlayerScreen(
                viewModel = viewModel,
                navController = navController
            )
        }
        composable(
            "winnerScreen/{playerId}",
            arguments = listOf(navArgument("playerId") { type = NavType.IntType })
        ) { backStackEntry ->
            val playerId = backStackEntry.arguments?.getInt("playerId") ?: 0
            val players by viewModel.allPlayers.collectAsState() // Collect as state

            // Find the player in the current list
            val player = players.find { it.id == playerId }

            if (player != null) {
                LoserScreen(
                    player = player,
                    navController = navController
                )
            } else {
                // Fallback: Show error or navigate back
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            }
        }
    }
}