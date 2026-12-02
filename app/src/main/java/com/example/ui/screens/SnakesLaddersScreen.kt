package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.engine.SnakesLaddersPlayer
import com.example.engine.SnakesLaddersState
import com.example.model.PlayerType
import com.example.model.TurnPhase
import com.example.ui.components.DicePod
import com.example.ui.components.SnakesLaddersBoardCanvas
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
fun SnakesLaddersScreen(
    state: SnakesLaddersState,
    preferences: UserPreferences,
    hapticTrigger: Long,
    onRollDice: () -> Unit,
    onStartMode: (vsBots: Boolean, playerCount: Int) -> Unit,
    onRestartMatch: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenSettings: () -> Unit,
    onLeaveMatch: () -> Unit
) {
    var showLeaveDialog by remember { mutableStateOf(false) }
    var vsBotsMode by remember { mutableStateOf(true) }
    var playerCount by remember { mutableIntStateOf(state.players.size) }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(hapticTrigger) {
        if (hapticTrigger > 0L) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    BackHandler {
        if (state.isGameOver) onLeaveMatch() else showLeaveDialog = true
    }

    val canHumanRoll = state.phase == TurnPhase.WAITING_TO_ROLL &&
        state.currentPlayer.type == PlayerType.HUMAN

    Scaffold(
        containerColor = MidnightBg,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (state.isGameOver) onLeaveMatch() else showLeaveDialog = true },
                        modifier = Modifier.testTag("sl_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = TextPrimary
                        )
                    }
                    Text(
                        text = "Saap Sidhi",
                        style = MaterialTheme.typography.titleLarge,
                        color = BrassGold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onRestartMatch,
                        modifier = Modifier.testTag("sl_restart_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Restart match", tint = TextPrimary)
                    }
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("sl_sound_toggle")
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
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("sl_settings_button")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = TextPrimary)
                    }
                }
            }

            // Quick Mode / Player Count Switcher Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = vsBotsMode,
                    onClick = {
                        vsBotsMode = true
                        onStartMode(true, playerCount)
                    },
                    label = { Text("vs Bots") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrassGold,
                        selectedLabelColor = TextOnGold,
                        containerColor = MidnightCard,
                        labelColor = TextPrimary
                    )
                )
                FilterChip(
                    selected = !vsBotsMode,
                    onClick = {
                        vsBotsMode = false
                        onStartMode(false, playerCount)
                    },
                    label = { Text("Pass & Play") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrassGold,
                        selectedLabelColor = TextOnGold,
                        containerColor = MidnightCard,
                        labelColor = TextPrimary
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
                listOf(2, 3, 4).forEach { count ->
                    FilterChip(
                        selected = playerCount == count,
                        onClick = {
                            playerCount = count
                            onStartMode(vsBotsMode, count)
                        },
                        label = { Text("${count}P") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrassGold,
                            selectedLabelColor = TextOnGold,
                            containerColor = MidnightCard,
                            labelColor = TextPrimary
                        )
                    )
                }
            }

            // Player Cards Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.players.forEach { player ->
                    SaapSidhiPlayerChip(
                        player = player,
                        isTurn = player.color == state.currentPlayer.color && !state.isGameOver,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 10x10 Snakes & Ladders Board
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                SnakesLaddersBoardCanvas(
                    state = state,
                    boardTheme = preferences.boardTheme
                )
            }

            // Dice Control Bar
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MidnightCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.5.dp,
                        color = state.currentPlayer.color.primaryColor().copy(alpha = 0.7f),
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
                                    .background(state.currentPlayer.color.primaryColor())
                            )
                            Text(
                                text = state.currentPlayer.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = state.statusMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (canHumanRoll) BrassGold else TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    DicePod(
                        value = state.diceValue,
                        activeColor = state.currentPlayer.color,
                        isRolling = state.phase == TurnPhase.ROLLING_DICE,
                        canRoll = canHumanRoll,
                        onRollClick = onRollDice
                    )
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
                    colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = TextOnGold)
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

    if (state.isGameOver) {
        val winner = state.players.minByOrNull { it.finishRank ?: Int.MAX_VALUE }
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
                Text("${winner?.name ?: "Champion"} Wins!", style = MaterialTheme.typography.headlineMedium)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (winner?.type == PlayerType.HUMAN) {
                        Text(
                            text = "+150 Gold Coins Earned!",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrassGold
                        )
                    }
                    state.players.sortedBy { it.finishRank ?: Int.MAX_VALUE }.forEach { p ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MidnightElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("#${p.finishRank ?: "-"} ${p.name}", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                Text("Sq ${p.position} • 🪜${p.laddersClimbed} 🐍${p.snakesBitten}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onRestartMatch,
                    colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = TextOnGold)
                ) {
                    Text(stringResource(R.string.play_again))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onLeaveMatch) {
                    Text(stringResource(R.string.back_to_home), color = TextPrimary)
                }
            }
        )
    }
}

@Composable
private fun SaapSidhiPlayerChip(
    player: SnakesLaddersPlayer,
    isTurn: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .border(
                width = if (isTurn) 2.dp else 1.dp,
                color = if (isTurn) BrassGold else player.color.primaryColor().copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        color = if (isTurn) MidnightElevated else MidnightCard
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(player.color.primaryColor()),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (player.type == PlayerType.BOT) Icons.Rounded.SmartToy else Icons.Rounded.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                }
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (player.position == 0) "Start" else "Sq ${player.position}",
                style = MaterialTheme.typography.labelSmall,
                color = if (isTurn) BrassGold else TextSecondary
            )
        }
    }
}
