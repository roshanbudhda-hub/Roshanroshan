package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserPreferences
import com.example.model.GameState
import com.example.model.PlayerColor
import com.example.model.PlayerState
import com.example.model.PlayerType
import com.example.model.TurnPhase
import com.example.ui.components.DicePod
import com.example.ui.components.LudoBoardCanvas
import com.example.ui.components.PlayerBadgeCard
import com.example.ui.theme.BrassGold
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.primaryColor

@Composable
fun GameScreen(
    gameState: GameState,
    preferences: UserPreferences,
    hapticTrigger: Long,
    onRollDice: () -> Unit,
    onSelectToken: (Int) -> Unit,
    onRestartMatch: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenRules: () -> Unit,
    onLeaveMatch: () -> Unit
) {
    var showLeaveDialog by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(hapticTrigger) {
        if (hapticTrigger > 0L) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    BackHandler {
        if (gameState.isGameOver) {
            onLeaveMatch()
        } else {
            showLeaveDialog = true
        }
    }

    val playerByColor = gameState.players.associateBy { it.color }
    val currentColor = gameState.currentPlayer.color
    val canHumanRoll = gameState.phase == TurnPhase.WAITING_TO_ROLL &&
        gameState.currentPlayer.type == PlayerType.HUMAN

    Scaffold(
        containerColor = MidnightBg,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            // Top Game Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (gameState.isGameOver) onLeaveMatch() else showLeaveDialog = true
                        },
                        modifier = Modifier.testTag("game_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = TextPrimary
                        )
                    }
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = BrassGold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onRestartMatch,
                        modifier = Modifier.testTag("game_restart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Restart match",
                            tint = TextPrimary
                        )
                    }
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("game_sound_toggle")
                    ) {
                        Icon(
                            imageVector = if (preferences.soundEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = stringResource(R.string.cd_sound_toggle),
                            tint = if (preferences.soundEnabled) BrassGold else TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onOpenRules,
                        modifier = Modifier.testTag("game_rules_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = stringResource(R.string.cd_rules),
                            tint = TextPrimary
                        )
                    }
                }
            }

            // Adaptive Board + Player HUD Area
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val isWideLayout = maxWidth > maxHeight * 1.05f

                if (isWideLayout) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(1.2f),
                            contentAlignment = Alignment.Center
                        ) {
                            LudoBoardCanvas(
                                gameState = gameState,
                                onTokenTapped = onSelectToken,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(vertical = 4.dp)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                gameState.players.forEach { player ->
                                    PlayerBadgeCard(
                                        player = player,
                                        isCurrentTurn = player.color == currentColor && !gameState.isGameOver
                                    )
                                }
                            }

                            DiceControlBar(
                                gameState = gameState,
                                canHumanRoll = canHumanRoll,
                                onRollDice = onRollDice
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top 2 Corners: Red (top-left) & Green (top-right)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TopCornerSlot(
                                player = playerByColor[PlayerColor.RED],
                                isCurrentTurn = currentColor == PlayerColor.RED && !gameState.isGameOver,
                                modifier = Modifier.weight(1f)
                            )
                            TopCornerSlot(
                                player = playerByColor[PlayerColor.GREEN],
                                isCurrentTurn = currentColor == PlayerColor.GREEN && !gameState.isGameOver,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Square 15x15 Board
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            LudoBoardCanvas(
                                gameState = gameState,
                                onTokenTapped = onSelectToken
                            )
                        }

                        // Bottom 2 Corners: Blue (bottom-left) & Yellow (bottom-right)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TopCornerSlot(
                                player = playerByColor[PlayerColor.BLUE],
                                isCurrentTurn = currentColor == PlayerColor.BLUE && !gameState.isGameOver,
                                modifier = Modifier.weight(1f)
                            )
                            TopCornerSlot(
                                player = playerByColor[PlayerColor.YELLOW],
                                isCurrentTurn = currentColor == PlayerColor.YELLOW && !gameState.isGameOver,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Interactive Dice Pod & Turn Banner
                        DiceControlBar(
                            gameState = gameState,
                            canHumanRoll = canHumanRoll,
                            onRollDice = onRollDice
                        )
                    }
                }
            }
        }
    }

    if (showLeaveDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            containerColor = MidnightSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text(stringResource(R.string.leave_match_title)) },
            text = { Text(stringResource(R.string.leave_match_message)) },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaveDialog = false
                        onLeaveMatch()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassGold,
                        contentColor = TextOnGold
                    )
                ) {
                    Text(stringResource(R.string.leave))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveDialog = false }) {
                    Text(stringResource(R.string.stay), color = TextPrimary)
                }
            }
        )
    }

    if (gameState.isGameOver) {
        VictoryPodiumDialog(
            gameState = gameState,
            onPlayAgain = onRestartMatch,
            onBackHome = onLeaveMatch
        )
    }
}

@Composable
private fun TopCornerSlot(
    player: PlayerState?,
    isCurrentTurn: Boolean,
    modifier: Modifier = Modifier
) {
    if (player != null) {
        PlayerBadgeCard(
            player = player,
            isCurrentTurn = isCurrentTurn,
            modifier = modifier
        )
    } else {
        Spacer(modifier = modifier)
    }
}

@Composable
private fun DiceControlBar(
    gameState: GameState,
    canHumanRoll: Boolean,
    onRollDice: () -> Unit
) {
    val activeColor = gameState.currentPlayer.color
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MidnightCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                color = activeColor.primaryColor().copy(alpha = 0.7f),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(activeColor.primaryColor())
                    )
                    Text(
                        text = gameState.currentPlayer.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = gameState.statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (canHumanRoll) BrassGold else TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("game_status_text")
                )
            }

            DicePod(
                value = gameState.diceValue,
                activeColor = activeColor,
                isRolling = gameState.phase == TurnPhase.ROLLING_DICE,
                canRoll = canHumanRoll,
                onRollClick = onRollDice
            )
        }
    }
}

@Composable
private fun VictoryPodiumDialog(
    gameState: GameState,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    val rankedPlayers = gameState.players.sortedBy { it.finishRank ?: Int.MAX_VALUE }
    val winner = rankedPlayers.firstOrNull()

    AlertDialog(
        onDismissRequest = {},
        containerColor = MidnightSurface,
        titleContentColor = BrassGold,
        textContentColor = TextPrimary,
        icon = {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = BrassGold,
                modifier = Modifier.size(44.dp)
            )
        },
        title = {
            Text(
                text = "${winner?.name ?: "Champion"} Wins!",
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Final Standings",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextSecondary
                )
                rankedPlayers.forEach { player ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MidnightElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "#${player.finishRank ?: "-"}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BrassGold
                                )
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(player.color.primaryColor())
                                )
                                Text(
                                    text = player.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "${player.capturesMade} captures • ${player.sixesRolled}×6",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onPlayAgain,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrassGold,
                    contentColor = TextOnGold
                ),
                modifier = Modifier.testTag("victory_play_again")
            ) {
                Text(stringResource(R.string.play_again))
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onBackHome,
                modifier = Modifier.testTag("victory_home")
            ) {
                Text(stringResource(R.string.back_to_home), color = TextPrimary)
            }
        }
    )
}
