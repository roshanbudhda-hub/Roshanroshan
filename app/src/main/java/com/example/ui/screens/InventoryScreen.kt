package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UserPreferences
import com.example.model.BoardTheme
import com.example.model.PlayerColor
import com.example.model.TokenStyle
import com.example.ui.components.TokenSkinPreview
import com.example.ui.theme.BrassGold
import com.example.ui.theme.IvoryBoard
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WoodFrameOuter

@Composable
fun InventoryScreen(
    preferences: UserPreferences,
    onSelectOrUnlockToken: (TokenStyle) -> Unit,
    onSelectBoardTheme: (BoardTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "GOTI & BOARD INVENTORY",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = BrassGold
            )

            // Token Skins Section
            Text(
                text = "Select Goti (Token Style)",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TokenStyle.entries.forEach { style ->
                    val unlocked = preferences.isTokenUnlocked(style)
                    val equipped = preferences.tokenStyle == style
                    val canAfford = preferences.coins >= style.unlockCostCoins

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (equipped) Color(0xFF1A4FB8) else Color(0xFF071D4F),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (equipped) 2.dp else 1.dp,
                                color = if (equipped) BrassGold else Color.White.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .testTag("inventory_token_${style.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TokenSkinPreview(style = style, color = PlayerColor.RED)
                                TokenSkinPreview(style = style, color = PlayerColor.BLUE)
                                Column {
                                    Text(
                                        text = style.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = when {
                                            equipped -> "Equipped on board"
                                            unlocked -> "Unlocked"
                                            else -> "Unlock for ${style.unlockCostCoins} Coins"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (equipped) BrassGold else TextSecondary
                                    )
                                }
                            }

                            Button(
                                onClick = { onSelectOrUnlockToken(style) },
                                enabled = !equipped && (unlocked || canAfford),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (unlocked) BrassGold else Color(0xFF2E7D32),
                                    contentColor = if (unlocked) TextOnGold else Color.White
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (equipped) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                } else if (!unlocked) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                                }
                                Text(
                                    text = when {
                                        equipped -> " Active"
                                        unlocked -> "Equip"
                                        else -> " ${style.unlockCostCoins}"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Board Themes Section
            Text(
                text = "Select Board Theme",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                BoardTheme.entries.forEach { theme ->
                    val selected = preferences.boardTheme == theme
                    val swatches = when (theme) {
                        BoardTheme.ROYAL_WOOD -> WoodFrameOuter to IvoryBoard
                        BoardTheme.EMERALD_CLUB -> Color(0xFF0E3A2C) to Color(0xFFF3FAF5)
                        BoardTheme.MIDNIGHT_NEON -> Color(0xFF38BDF8) to Color(0xFF1B233C)
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) Color(0xFF1A4FB8) else Color(0xFF071D4F),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) BrassGold else Color.White.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectBoardTheme(theme) }
                            .testTag("inventory_theme_${theme.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(swatches.first)
                                        .border(1.dp, Color.White, CircleShape)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(swatches.second)
                                        .border(1.dp, Color.White, CircleShape)
                                )
                            }
                            Text(
                                text = theme.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) BrassGold else Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
