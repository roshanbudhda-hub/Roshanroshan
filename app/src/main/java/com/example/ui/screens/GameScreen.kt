package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.model.PlayerReaction
import com.example.model.PlayerState
import com.example.model.PlayerType
import com.example.model.TokenStyle
import com.example.model.TurnPhase
import com.example.ui.components.DicePod
import com.example.ui.components.LudoBoardCanvas
import com.example.ui.components.PlayerBadgeCard
import com.example.ui.components.RoyalBlueLudoBackdrop
import com.example.ui.components.TokenSkinPreview
import com.example.ui.theme.BrassGold
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.primaryColor

private val QUICK_REACTIONS = listOf(
    "🎲 Lucky!",
    "🔥 Catch me!",
    "😅 Oops!",
    "⚡ Boom!",
    "👑 GG!"
)

@Composable
fun GameScreen(
    gameState: GameState,
    preferences: UserPreferences,
    activeReaction: PlayerReaction?,
    hapticTrigger: Long,
    onRollDice: () -> Unit,
    onSelectToken: (Int) -> Unit,
    onSendReaction: (String) -> Unit,
    onRestartMatch: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenRules: () -> Unit,
    onLeaveMatch: () -> Unit
) {
    var showLeaveDialog by remember { mutableStateOf(false) }
    var showReactionBar by remember { mutableStateOf(false) }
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

    RoyalBlueLudoBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                // Compact Top Bar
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
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("game_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = Color.White
                            )
                        }
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrassGold
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onRestartMatch,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("game_restart_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Restart match",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("game_sound_toggle")
                        ) {
                            Icon(
                                imageVector = if (preferences.soundEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = stringResource(R.string.cd_sound_toggle),
                                tint = if (preferences.soundEnabled) BrassGold else TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("game_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Board themes and settings",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenRules,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("game_rules_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                contentDescription = stringResource(R.string.cd_rules),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Adaptive Play Store Board + Corner Dice Docks Layout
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
                                    .weight(1.25f),
                                contentAlignment = Alignment.Center
                            ) {
                                LudoBoardCanvas(
                                    gameState = gameState,
                                    boardTheme = preferences.boardTheme,
                                    tokenStyle = preferences.tokenStyle,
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
                                            isCurrentTurn = player.color == currentColor && !gameState.isGameOver,
                                            reaction = activeReaction
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFF071D4F))
                                        .border(1.5.dp, BrassGold, RoundedCornerShape(16.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = gameState.statusMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("game_status_text")
                                    )
                                    DicePod(
                                        value = gameState.diceValue,
                                        activeColor = currentColor,
                                        isRolling = gameState.phase == TurnPhase.ROLLING_DICE,
                                        canRoll = canHumanRoll,
                                        onRollClick = onRollDice,
                                        size = 58.dp
                                    )
                                }
                            }
                        }
                    } else {
                        // Portrait Layout: Top Corner Docks -> 15x15 Board -> Bottom Corner Docks
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 560.dp)
                                .align(Alignment.Center),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Top Corner Docks: RED (Left) & GREEN (Right)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                CornerDockSlot(
                                    player = playerByColor[PlayerColor.RED],
                                    tokenFirst = true,
                                    gameState = gameState,
                                    tokenStyle = preferences.tokenStyle,
                                    canHumanRoll = canHumanRoll,
                                    activeReaction = activeReaction,
                                    onRollDice = onRollDice
                                )
                                CornerDockSlot(
                                    player = playerByColor[PlayerColor.GREEN],
                                    tokenFirst = false,
                                    gameState = gameState,
                                    tokenStyle = preferences.tokenStyle,
                                    canHumanRoll = canHumanRoll,
                                    activeReaction = activeReaction,
                                    onRollDice = onRollDice
                                )
                            }

                            // Center 15x15 Crisp Play Store Board
                            LudoBoardCanvas(
                                gameState = gameState,
                                boardTheme = preferences.boardTheme,
                                tokenStyle = preferences.tokenStyle,
                                onTokenTapped = onSelectToken,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Bottom Corner Docks: BLUE (Left) & YELLOW (Right)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                CornerDockSlot(
                                    player = playerByColor[PlayerColor.BLUE],
                                    tokenFirst = true,
                                    gameState = gameState,
                                    tokenStyle = preferences.tokenStyle,
                                    canHumanRoll = canHumanRoll,
                                    activeReaction = activeReaction,
                                    onRollDice = onRollDice
                                )
                                CornerDockSlot(
                                    player = playerByColor[PlayerColor.YELLOW],
                                    tokenFirst = false,
                                    gameState = gameState,
                                    tokenStyle = preferences.tokenStyle,
                                    canHumanRoll = canHumanRoll,
                                    activeReaction = activeReaction,
                                    onRollDice = onRollDice
                                )
                            }
                        }
                    }
                }

                // Expandable Quick Reactions Tray
                AnimatedVisibility(visible = showReactionBar) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QUICK_REACTIONS.forEach { reactionText ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF0A2E7A),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, BrassGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        onSendReaction(reactionText)
                                        showReactionBar = false
                                    }
                            ) {
                                Text(
                                    text = reactionText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Utility Strip (Circular Gold-Bordered Menu Button + Status Pill)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0A2E7A))
                            .border(2.dp, BrassGold, CircleShape)
                            .clickable { showReactionBar = !showReactionBar }
                            .testTag("game_reaction_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                            contentDescription = "Quick reactions menu",
                            tint = BrassGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF061B4A).copy(alpha = 0.88f),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BrassGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(currentColor.primaryColor())
                                )
                                Text(
                                    text = gameState.statusMessage,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (canHumanRoll) BrassGold else Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("game_status_text")
                                )
                            }
                            if (gameState.recentRolls.isNotEmpty()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    gameState.recentRolls.takeLast(3).forEach { roll ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(if (roll == 6) BrassGold else Color(0xFF154EC1))
                                                .padding(horizontal = 5.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = roll.toString(),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (roll == 6) TextOnGold else Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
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

/**
 * Screenshot-matching Corner Dice & Token Dock attached directly above/below each player's corner yard.
 */
@Composable
private fun CornerDockSlot(
    player: PlayerState?,
    tokenFirst: Boolean,
    gameState: GameState,
    tokenStyle: TokenStyle,
    canHumanRoll: Boolean,
    activeReaction: PlayerReaction?,
    onRollDice: () -> Unit
) {
    if (player == null) {
        Spacer(modifier = Modifier.size(width = 112.dp, height = 60.dp))
        return
    }

    val isCurrentTurn = gameState.currentPlayer.color == player.color && !gameState.isGameOver
    val showBouncingArrow = isCurrentTurn && canHumanRoll
    val reactionForPlayer = activeReaction?.takeIf { it.color == player.color }

    val arrowTransition = rememberInfiniteTransition(label = "turnArrow")
    val arrowShift by arrowTransition.animateFloat(
        initialValue = 0f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrowShift"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (!tokenFirst && showBouncingArrow) {
            TurnPointerArrow(
                pointLeft = false,
                modifier = Modifier.offset(x = (-arrowShift).dp)
            )
        }
        if (!tokenFirst && reactionForPlayer != null) {
            ReactionPill(reactionForPlayer.label)
        }

        // Royal Blue + Gold-Bordered Corner Dock Box
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.verticalGradient(
                        if (isCurrentTurn) {
                            listOf(Color(0xFF1D60DC), Color(0xFF0B358F))
                        } else {
                            listOf(Color(0xFF1140A3), Color(0xFF08225A))
                        }
                    )
                )
                .border(
                    width = if (isCurrentTurn) 2.2.dp else 1.5.dp,
                    color = if (isCurrentTurn) Color(0xFFFFE57F) else BrassGold.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 6.dp, vertical = 5.dp)
        ) {
            val tokenBadge: @Composable () -> Unit = {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0D44B3).copy(alpha = 0.75f)),
                    contentAlignment = Alignment.Center
                ) {
                    TokenSkinPreview(
                        style = tokenStyle,
                        color = player.color,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            val diceSlot: @Composable () -> Unit = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFFDF2F2), Color(0xFFEBC8C8))
                            )
                        )
                        .border(1.5.dp, Color(0xFFE5C16C), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCurrentTurn) {
                        DicePod(
                            value = gameState.diceValue,
                            activeColor = player.color,
                            isRolling = gameState.phase == TurnPhase.ROLLING_DICE,
                            canRoll = canHumanRoll,
                            onRollClick = onRollDice,
                            size = 44.dp
                        )
                    }
                }
            }

            if (tokenFirst) {
                tokenBadge()
                diceSlot()
            } else {
                diceSlot()
                tokenBadge()
            }
        }

        if (tokenFirst && showBouncingArrow) {
            TurnPointerArrow(
                pointLeft = true,
                modifier = Modifier.offset(x = arrowShift.dp)
            )
        }
        if (tokenFirst && reactionForPlayer != null) {
            ReactionPill(reactionForPlayer.label)
        }
    }
}

@Composable
private fun TurnPointerArrow(
    pointLeft: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(width = 24.dp, height = 22.dp)) {
        val w = size.width
        val h = size.height
        val path = if (pointLeft) {
            Path().apply {
                moveTo(0f, h * 0.50f)
                lineTo(w * 0.56f, 0f)
                lineTo(w * 0.56f, h * 0.28f)
                lineTo(w, h * 0.28f)
                lineTo(w, h * 0.72f)
                lineTo(w * 0.56f, h * 0.72f)
                lineTo(w * 0.56f, h)
                close()
            }
        } else {
            Path().apply {
                moveTo(w, h * 0.50f)
                lineTo(w * 0.44f, 0f)
                lineTo(w * 0.44f, h * 0.28f)
                lineTo(0f, h * 0.28f)
                lineTo(0f, h * 0.72f)
                lineTo(w * 0.44f, h * 0.72f)
                lineTo(w * 0.44f, h)
                close()
            }
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFFF6D00)))
        )
        drawPath(path = path, color = Color(0xFF4E2600), style = Stroke(width = 2.2f))
    }
}

@Composable
private fun ReactionPill(label: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = BrassGold
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = TextOnGold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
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
                if (winner?.type == PlayerType.HUMAN) {
                    val reward = if ((winner.tokens.size) >= 4) 250 else 150
                    Text(
                        text = "+$reward Gold Coins Earned!",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrassGold
                    )
                }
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
