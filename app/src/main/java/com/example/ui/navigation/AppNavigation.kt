package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.domain.model.BotDifficulty
import com.example.game.GameConfig
import com.example.ui.arena.ArenaSetupScreen
import com.example.ui.lobby.HazariLobbyScreen
import com.example.ui.scoreboard.ScoreboardScreen
import com.example.ui.table.GameTableScreen
import com.example.viewmodel.GameViewModel

object Routes {
    const val LOBBY = "lobby"
    const val ARENA_SETUP = "arena_setup"
    const val GAME_TABLE = "game_table/{difficulty}/{playerName}"
    const val SCOREBOARD = "scoreboard"

    fun gameTable(difficulty: String, playerName: String) = "game_table/$difficulty/$playerName"
}

@Composable
fun AppNavigation(navController: NavHostController) {
    val gameViewModel: GameViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.LOBBY) {
        composable(Routes.LOBBY) {
            HazariLobbyScreen(
                onBotArenaClick = { navController.navigate(Routes.ARENA_SETUP) },
                onTournamentClick = { /* Future */ },
                onFriendsClick = { /* Future */ }
            )
        }

        composable(Routes.ARENA_SETUP) {
            ArenaSetupScreen(
                onStartGame = { difficulty, playerName ->
                    navController.navigate(Routes.gameTable(difficulty.name, playerName)) {
                        popUpTo(Routes.LOBBY)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.GAME_TABLE,
            arguments = listOf(
                navArgument("difficulty") { type = NavType.StringType },
                navArgument("playerName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val difficulty = backStackEntry.arguments?.getString("difficulty") ?: "MEDIUM"
            val playerName = backStackEntry.arguments?.getString("playerName") ?: "Player"

            val config = GameConfig(
                humanPlayerName = playerName,
                botDifficulty = BotDifficulty.valueOf(difficulty),
                useAdaptiveDifficulty = true
            )

            // Start game when first entering
            if (gameViewModel.state.value.isLoading && gameViewModel.state.value.roundNumber == 0) {
                gameViewModel.startGame(config)
            }

            GameTableScreen(
                viewModel = gameViewModel,
                onNavigateToScoreboard = { navController.navigate(Routes.SCOREBOARD) },
                onNavigateToLobby = {
                    navController.navigate(Routes.LOBBY) {
                        popUpTo(Routes.LOBBY) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SCOREBOARD) {
            ScoreboardScreen(
                viewModel = gameViewModel,
                onNextRound = {
                    gameViewModel.startNewRound()
                    navController.popBackStack()
                },
                onBackToLobby = {
                    navController.navigate(Routes.LOBBY) {
                        popUpTo(Routes.LOBBY) { inclusive = true }
                    }
                }
            )
        }
    }
}
