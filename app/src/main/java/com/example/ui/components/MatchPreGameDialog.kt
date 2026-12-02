package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.ArrowLeft
import androidx.compose.material.icons.rounded.ArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.UserPreferences
import com.example.model.BoardTheme
import com.example.model.GameVariant
import com.example.model.PlayerColor
import com.example.model.TokenStyle
import com.example.ui.theme.BrassGold
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.TextOnGold

/**
 * Play Store-style Pre-Game Modal matching Screenshot 4:
 * Select Board Theme, Select Token Skin, Select Game (Classic / Quick), Player Count (2P/3P/4P), and Play Now CTA.
 */
@Composable
fun MatchPreGameDialog(
    title: String,
    preferences: UserPreferences,
    onSelectOrUnlockToken: (TokenStyle) -> Unit,
    onSelectBoardTheme: (BoardTheme) -> Unit,
    onOpenRules: () -> Unit,
    onDismiss: () -> Unit,
    onStartMatch: (variant: GameVariant, playerCount: Int) -> Unit
) {
    var selectedVariant by remember { mutableStateOf(GameVariant.CLASSIC) }
    var selectedPlayerCount by remember { mutableIntStateOf(4) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0A2E7A),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.5.dp, BrassGold, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF154EC1), Color(0xFF08235C))
                        )
                    )
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrassGold
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // SELECT THEME Strip (Screenshot 4 top banner)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BoardTheme.entries.forEach { theme ->
                        val active = preferences.boardTheme == theme
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) Color(0xFF1E63E0) else Color(0xFF071D4F),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = if (active) 1.8.dp else 1.dp,
                                    color = if (active) BrassGold else Color.White.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectBoardTheme(theme) }
                        ) {
                            Text(
                                text = theme.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (active) BrassGold else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // SELECT TOKEN Strip with golden left/right arrows
                Text(
                    text = "SELECT TOKEN",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrassGold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowLeft,
                        contentDescription = null,
                        tint = BrassGold,
                        modifier = Modifier.size(22.dp)
                    )
                    TokenStyle.entries.forEach { style ->
                        val unlocked = preferences.isTokenUnlocked(style)
                        val selected = preferences.tokenStyle == style
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Color(0xFF1C5CE0) else Color(0xFF071D4F))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) BrassGold else Color.White.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectOrUnlockToken(style) }
                                .padding(vertical = 7.dp)
                                .testTag("pregame_token_${style.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Box {
                                    TokenSkinPreview(style = style, color = PlayerColor.BLUE)
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(BrassGold)
                                                .align(Alignment.TopEnd),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = TextOnGold, modifier = Modifier.size(11.dp))
                                        }
                                    } else if (!unlocked) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF263238))
                                                .align(Alignment.TopEnd),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = BrassGold, modifier = Modifier.size(10.dp))
                                        }
                                    }
                                }
                                Text(
                                    text = if (unlocked) style.displayName else "${style.unlockCostCoins}🪙",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) BrassGold else Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ArrowRight,
                        contentDescription = null,
                        tint = BrassGold,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // SELECT GAME Header + Rules ? button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SELECT GAME",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrassGold
                    )
                    IconButton(
                        onClick = onOpenRules,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF071D4F))
                            .border(1.dp, BrassGold, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = "Game rules",
                            tint = BrassGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GameVariantOptionRow(
                        label = "Classic (4 Goti)",
                        selected = selectedVariant == GameVariant.CLASSIC,
                        accent = Color(0xFF1967D2),
                        onClick = { selectedVariant = GameVariant.CLASSIC }
                    )
                    GameVariantOptionRow(
                        label = "QUICK (2 Goti)",
                        selected = selectedVariant == GameVariant.QUICK,
                        accent = LudoGreen,
                        onClick = { selectedVariant = GameVariant.QUICK }
                    )
                }

                // Player Count
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(2, 3, 4).forEach { count ->
                        FilterChip(
                            selected = selectedPlayerCount == count,
                            onClick = { selectedPlayerCount = count },
                            label = { Text("$count Players", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrassGold,
                                selectedLabelColor = TextOnGold,
                                containerColor = Color(0xFF071D4F),
                                labelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Glossy Next / Play Button
                Button(
                    onClick = { onStartMatch(selectedVariant, selectedPlayerCount) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassGold,
                        contentColor = TextOnGold
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pregame_play_button")
                ) {
                    Text(
                        text = "Next  ▶",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun GameVariantOptionRow(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent else Color(0xFF082055))
            .border(
                width = 2.dp,
                color = if (selected) BrassGold else BrassGold.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (selected) BrassGold else Color(0xFF051334))
                .border(2.dp, BrassGold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = TextOnGold, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}
