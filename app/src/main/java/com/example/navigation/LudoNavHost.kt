package com.example.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.RulesBottomSheet
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MatchSetupScreen
import com.example.ui.screens.SnakesLaddersScreen
import com.example.ui.screens.SplashScreen
import com.example.viewmodel.LudoViewModel
import com.example.viewmodel.SnakesLaddersViewModel

const val ROUTE_SPLASH = "splash"
const val ROUTE_HOME = "home"
const val ROUTE_SETUP = "setup"
const val ROUTE_GAME = "game"
const val ROUTE_SAAP_SIDHI = "saap_sidhi"

@Composable
fun LudoNavHost(
    ludoViewModel: LudoViewModel = viewModel(),
    snakesLaddersViewModel: SnakesLaddersViewModel = viewModel()
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, ludoViewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> ludoViewModel.onAppForeground()
                Lifecycle.Event.ON_PAUSE -> ludoViewModel.onAppBackground()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val navController = rememberNavController()
    val preferences by ludoViewModel.preferences.collectAsStateWithLifecycle()
    val setupState by ludoViewModel.setupState.collectAsStateWithLifecycle()
    val gameState by ludoViewModel.gameState.collectAsStateWithLifecycle()
    val activeReaction by ludoViewModel.activeReaction.collectAsStateWithLifecycle()
    val hapticTrigger by ludoViewModel.hapticTrigger.collectAsStateWithLifecycle()

    val slState by snakesLaddersViewModel.state.collectAsStateWithLifecycle()
    val slHapticTrigger by snakesLaddersViewModel.hapticTrigger.collectAsStateWithLifecycle()

    var showRulesSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    NavHost(
        navController = navController,
        startDestination = ROUTE_SPLASH
    ) {
        composable(ROUTE_SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(ROUTE_HOME) {
                        popUpTo(ROUTE_SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(ROUTE_HOME) {
            HomeScreen(
                preferences = preferences,
                onStartConfiguredMatch = { vsBots, variant, playerCount ->
                    ludoViewModel.startMatchWithConfig(
                        vsBots = vsBots,
                        variant = variant,
                        playerCount = playerCount
                    )
                    navController.navigate(ROUTE_GAME)
                },
                onQuickBlitz = {
                    ludoViewModel.playUiTap()
                    ludoViewModel.startQuickBlitzVsBots()
                    navController.navigate(ROUTE_GAME)
                },
                onTwoPlayerDuel = {
                    ludoViewModel.playUiTap()
                    ludoViewModel.startQuickTwoPlayerDuel()
                    navController.navigate(ROUTE_GAME)
                },
                onPlaySaapSidhi = {
                    ludoViewModel.playUiTap()
                    snakesLaddersViewModel.startNewMatch(vsBots = true, playerCount = 2)
                    navController.navigate(ROUTE_SAAP_SIDHI)
                },
                onCustomMatch = {
                    ludoViewModel.playUiTap()
                    navController.navigate(ROUTE_SETUP)
                },
                onClaimDailyBonus = ludoViewModel::claimDailyBonus,
                onSelectOrUnlockToken = ludoViewModel::selectOrUnlockTokenStyle,
                onSelectBoardTheme = {
                    ludoViewModel.playUiTap()
                    ludoViewModel.setBoardTheme(it)
                },
                onPerformSpin = ludoViewModel::performLuckySpin,
                onToggleMusic = ludoViewModel::toggleMusic,
                onToggleSound = ludoViewModel::toggleSound,
                onOpenSettings = {
                    ludoViewModel.playUiTap()
                    showSettingsSheet = true
                },
                onOpenRules = {
                    ludoViewModel.playUiTap()
                    showRulesSheet = true
                },
                onUiTap = ludoViewModel::playUiTap
            )
        }

        composable(ROUTE_SETUP) {
            MatchSetupScreen(
                setupState = setupState,
                preferences = preferences,
                onBack = {
                    ludoViewModel.playUiTap()
                    navController.popBackStack()
                },
                onSelectVariant = {
                    ludoViewModel.playUiTap()
                    ludoViewModel.updateGameVariant(it)
                },
                onSelectPlayerCount = {
                    ludoViewModel.playUiTap()
                    ludoViewModel.updatePlayerCount(it)
                },
                onApplyPreset = { count, bots ->
                    ludoViewModel.playUiTap()
                    ludoViewModel.applySetupPreset(count, bots)
                },
                onUpdateSeatName = ludoViewModel::updateSeatName,
                onToggleSeatType = {
                    ludoViewModel.playUiTap()
                    ludoViewModel.toggleSeatType(it)
                },
                onToggleTripleSix = {
                    ludoViewModel.playUiTap()
                    ludoViewModel.setTripleSixForfeit(it)
                },
                onToggleSafeStars = {
                    ludoViewModel.playUiTap()
                    ludoViewModel.setSafeStarsEnabled(it)
                },
                onToggleAutoMove = {
                    ludoViewModel.playUiTap()
                    ludoViewModel.setAutoMoveSingleOption(it)
                },
                onStartMatch = {
                    ludoViewModel.playUiTap()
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
                activeReaction = activeReaction,
                hapticTrigger = hapticTrigger,
                onRollDice = ludoViewModel::onHumanRollDice,
                onSelectToken = ludoViewModel::onHumanSelectToken,
                onSendReaction = {
                    ludoViewModel.playUiTap()
                    ludoViewModel.sendHumanReaction(it)
                },
                onRestartMatch = {
                    ludoViewModel.playUiTap()
                    ludoViewModel.restartCurrentMatch()
                },
                onToggleSound = ludoViewModel::toggleSound,
                onOpenSettings = {
                    ludoViewModel.playUiTap()
                    showSettingsSheet = true
                },
                onOpenRules = {
                    ludoViewModel.playUiTap()
                    showRulesSheet = true
                },
                onLeaveMatch = {
                    ludoViewModel.playUiTap()
                    ludoViewModel.abortMatch()
                    navController.popBackStack(ROUTE_HOME, inclusive = false)
                }
            )
        }

        composable(ROUTE_SAAP_SIDHI) {
            SnakesLaddersScreen(
                state = slState,
                preferences = preferences,
                hapticTrigger = slHapticTrigger,
                onRollDice = snakesLaddersViewModel::onHumanRollDice,
                onStartMode = { bots, count ->
                    ludoViewModel.playUiTap()
                    snakesLaddersViewModel.startNewMatch(bots, count)
                },
                onRestartMatch = {
                    ludoViewModel.playUiTap()
                    snakesLaddersViewModel.restartMatch()
                },
                onToggleSound = ludoViewModel::toggleSound,
                onOpenSettings = {
                    ludoViewModel.playUiTap()
                    showSettingsSheet = true
                },
                onLeaveMatch = {
                    ludoViewModel.playUiTap()
                    snakesLaddersViewModel.abortMatch()
                    navController.popBackStack(ROUTE_HOME, inclusive = false)
                }
            )
        }
    }

    if (showRulesSheet) {
        RulesBottomSheet(onDismiss = { showRulesSheet = false })
    }

    if (showSettingsSheet) {
        SettingsBottomSheet(
            preferences = preferences,
            onSelectBoardTheme = {
                ludoViewModel.playUiTap()
                ludoViewModel.setBoardTheme(it)
            },
            onToggleMusic = ludoViewModel::toggleMusic,
            onToggleSound = ludoViewModel::toggleSound,
            onToggleHaptics = {
                ludoViewModel.playUiTap()
                ludoViewModel.toggleHaptics()
            },
            onToggleTripleSix = {
                ludoViewModel.playUiTap()
                ludoViewModel.setTripleSixForfeit(it)
            },
            onToggleSafeStars = {
                ludoViewModel.playUiTap()
                ludoViewModel.setSafeStarsEnabled(it)
            },
            onToggleAutoMove = {
                ludoViewModel.playUiTap()
                ludoViewModel.setAutoMoveSingleOption(it)
            },
            onResetStats = {
                ludoViewModel.playUiTap()
                ludoViewModel.resetStats()
            },
            onDismiss = { showSettingsSheet = false }
        )
    }
}
