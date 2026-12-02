package com.example.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.RulesBottomSheet
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MatchSetupScreen
import com.example.viewmodel.LudoViewModel

const val ROUTE_HOME = "home"
const val ROUTE_SETUP = "setup"
const val ROUTE_GAME = "game"

@Composable
fun LudoNavHost(
    ludoViewModel: LudoViewModel = viewModel()
) {
    val navController = rememberNavController()
    val preferences by ludoViewModel.preferences.collectAsStateWithLifecycle()
    val setupState by ludoViewModel.setupState.collectAsStateWithLifecycle()
    val gameState by ludoViewModel.gameState.collectAsStateWithLifecycle()
    val hapticTrigger by ludoViewModel.hapticTrigger.collectAsStateWithLifecycle()

    var showRulesSheet by remember { mutableStateOf(false) }

    NavHost(
        navController = navController,
        startDestination = ROUTE_HOME
    ) {
        composable(ROUTE_HOME) {
            HomeScreen(
                preferences = preferences,
                onPlayVsBots = {
                    ludoViewModel.startQuickVsBots()
                    navController.navigate(ROUTE_GAME)
                },
                onPassAndPlay = {
                    ludoViewModel.startQuickPassAndPlay()
                    navController.navigate(ROUTE_GAME)
                },
                onCustomMatch = {
                    navController.navigate(ROUTE_SETUP)
                },
                onToggleSound = ludoViewModel::toggleSound,
                onOpenRules = { showRulesSheet = true }
            )
        }

        composable(ROUTE_SETUP) {
            MatchSetupScreen(
                setupState = setupState,
                preferences = preferences,
                onBack = { navController.popBackStack() },
                onSelectPlayerCount = ludoViewModel::updatePlayerCount,
                onApplyPreset = ludoViewModel::applySetupPreset,
                onUpdateSeatName = ludoViewModel::updateSeatName,
                onToggleSeatType = ludoViewModel::toggleSeatType,
                onToggleTripleSix = ludoViewModel::setTripleSixForfeit,
                onToggleSafeStars = ludoViewModel::setSafeStarsEnabled,
                onToggleAutoMove = ludoViewModel::setAutoMoveSingleOption,
                onStartMatch = {
                    ludoViewModel.startMatchFromSetup()
                    navController.navigate(ROUTE_GAME) {
                        popUpTo(ROUTE_HOME)
                    }
                }
            )
        }

        composable(ROUTE_GAME) {
            GameScreen(
                gameState = gameState,
                preferences = preferences,
                hapticTrigger = hapticTrigger,
                onRollDice = ludoViewModel::onHumanRollDice,
                onSelectToken = ludoViewModel::onHumanSelectToken,
                onRestartMatch = ludoViewModel::restartCurrentMatch,
                onToggleSound = ludoViewModel::toggleSound,
                onOpenRules = { showRulesSheet = true },
                onLeaveMatch = {
                    ludoViewModel.abortMatch()
                    navController.popBackStack(ROUTE_HOME, inclusive = false)
                }
            )
        }
    }

    if (showRulesSheet) {
        RulesBottomSheet(onDismiss = { showRulesSheet = false })
    }
}
