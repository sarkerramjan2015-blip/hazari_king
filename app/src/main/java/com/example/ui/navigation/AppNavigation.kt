package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.data.bluetooth.BluetoothGameService
import com.example.domain.model.BotDifficulty
import com.example.game.GameConfig
import com.example.ui.arena.ArenaSetupScreen
import com.example.ui.bluetooth.BluetoothTableScreen
import com.example.ui.friends.FriendsTableScreen
import com.example.ui.lobby.HazariLobbyScreen
import com.example.ui.profile.AvatarSelectionScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.scoreboard.ScoreboardScreen
import com.example.ui.shop.ShopScreen
import com.example.ui.table.GameTableScreen
import com.example.viewmodel.GameViewModel

object Routes {
    const val LOBBY = "lobby"
    const val ARENA_SETUP = "arena_setup"
    const val GAME_TABLE = "game_table/{difficulty}/{playerName}"
    const val SCOREBOARD = "scoreboard"
    const val PROFILE = "profile"
    const val AVATAR_SELECTION = "avatar_selection"
    const val SHOP = "shop"
    const val FRIENDS_TABLE = "friends_table"
    const val BLUETOOTH_TABLE = "bluetooth_table"

    fun gameTable(difficulty: String, playerName: String) = "game_table/$difficulty/$playerName"
}

@Composable
fun AppNavigation(navController: NavHostController) {
    val gameViewModel: GameViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.LOBBY) {
        composable(Routes.LOBBY) {
            HazariLobbyScreen(
                onBotArenaClick = { navController.navigate(Routes.ARENA_SETUP) },
                onTournamentClick = { /* Future: Firebase required */ },
                onFriendsClick = { navController.navigate(Routes.FRIENDS_TABLE) },
                onBluetoothClick = { navController.navigate(Routes.BLUETOOTH_TABLE) },
                onProfileClick = { navController.navigate(Routes.PROFILE) },
                onShopClick = { navController.navigate(Routes.SHOP) }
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

        composable(Routes.PROFILE) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val statsStorage = remember { com.example.data.storage.PlayerStatsStorage(context) }
            val stats = remember { statsStorage.getStats() }

            ProfileScreen(
                stats = stats,
                onBack = { navController.popBackStack() },
                onEditProfile = { navController.navigate(Routes.AVATAR_SELECTION) }
            )
        }

        composable(Routes.AVATAR_SELECTION) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val statsStorage = remember { com.example.data.storage.PlayerStatsStorage(context) }
            val stats = remember { statsStorage.getStats() }
            var selectedAvatar by remember { mutableIntStateOf(stats.avatarIndex) }

            AvatarSelectionScreen(
                currentAvatarIndex = selectedAvatar,
                onSelect = { index ->
                    selectedAvatar = index
                    statsStorage.updateAvatar(index)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SHOP) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val statsStorage = remember { com.example.data.storage.PlayerStatsStorage(context) }
            val stats = remember { statsStorage.getStats() }

            ShopScreen(
                stats = stats,
                onBack = { navController.popBackStack() },
                onPurchaseCoins = { pkg -> statsStorage.addCoins(pkg.coins) },
                onPurchaseGems = { pkg -> statsStorage.addGems(pkg.gems) },
                onPurchaseOffer = { offer ->
                    statsStorage.addCoins(offer.coins)
                    statsStorage.addGems(offer.gems)
                },
                onClaimDaily = { statsStorage.addCoins(500) },
                onWatchAd = { statsStorage.addCoins(200) },
                onLuckySpin = {
                    val reward = (100..5000).random()
                    statsStorage.addCoins(reward.toLong())
                }
            )
        }

        composable(Routes.FRIENDS_TABLE) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val statsStorage = remember { com.example.data.storage.PlayerStatsStorage(context) }
            val stats = remember { statsStorage.getStats() }
            val playerId = remember { "player_${System.currentTimeMillis()}" }

            FriendsTableScreen(
                currentPlayerId = playerId,
                currentPlayerName = stats.displayName,
                onBack = { navController.popBackStack() },
                onStartGame = { room ->
                    navController.navigate(Routes.gameTable("MEDIUM", stats.displayName)) {
                        popUpTo(Routes.LOBBY)
                    }
                }
            )
        }

        composable(Routes.BLUETOOTH_TABLE) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val statsStorage = remember { com.example.data.storage.PlayerStatsStorage(context) }
            val stats = remember { statsStorage.getStats() }
            val bluetoothService = remember { BluetoothGameService(context) }

            BluetoothTableScreen(
                bluetoothService = bluetoothService,
                playerName = stats.displayName,
                onBack = { navController.popBackStack() },
                onStartGame = { players ->
                    navController.navigate(Routes.gameTable("MEDIUM", stats.displayName)) {
                        popUpTo(Routes.LOBBY)
                    }
                }
            )
        }
    }
}
