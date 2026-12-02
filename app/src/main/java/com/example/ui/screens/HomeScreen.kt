package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Stairs
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserPreferences
import com.example.model.BoardTheme
import com.example.model.GameVariant
import com.example.model.TokenStyle
import com.example.ui.components.MatchPreGameDialog
import com.example.ui.components.RoshanLudoLogoEmblem
import com.example.ui.components.RoyalBlueLudoBackdrop
import com.example.ui.theme.BrassGold
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoRed
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextSecondary

private enum class HubTab(val label: String, val icon: ImageVector) {
    HOME("HOME", Icons.Rounded.Home),
    SPIN("SPIN", Icons.Rounded.Casino),
    INVENTORY("INVENTORY", Icons.Rounded.Inventory2),
    PROFILE("PROFILE", Icons.Rounded.Person)
}

@Composable
fun HomeScreen(
    preferences: UserPreferences,
    onStartConfiguredMatch: (vsBots: Boolean, variant: GameVariant, playerCount: Int) -> Unit,
    onQuickBlitz: () -> Unit,
    onTwoPlayerDuel: () -> Unit,
    onPlaySaapSidhi: () -> Unit,
    onCustomMatch: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onSelectOrUnlockToken: (TokenStyle) -> Unit,
    onSelectBoardTheme: (BoardTheme) -> Unit,
    onPerformSpin: (coinsWon: Int, diamondsWon: Int, useFreeSpin: Boolean) -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenRules: () -> Unit,
    onUiTap: () -> Unit
) {
    var activeTab by rememberSaveable { mutableStateOf(HubTab.HOME) }
    var preGameVsBots by remember { mutableStateOf<Boolean?>(null) }

    BackHandler(enabled = activeTab != HubTab.HOME) {
        onUiTap()
        activeTab = HubTab.HOME
    }

    RoyalBlueLudoBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                LobbyTopBar(
                    preferences = preferences,
                    onProfileClick = {
                        onUiTap()
                        activeTab = HubTab.PROFILE
                    },
                    onToggleMusic = onToggleMusic,
                    onToggleSound = onToggleSound,
                    onOpenSettings = onOpenSettings
                )
            },
            bottomBar = {
                LobbyBottomNavBar(
                    activeTab = activeTab,
                    onSelectTab = { tab ->
                        onUiTap()
                        activeTab = tab
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (activeTab) {
                    HubTab.HOME -> HomeLobbyContent(
                        preferences = preferences,
                        onOpenVsComputerModal = {
                            onUiTap()
                            preGameVsBots = true
                        },
                        onOpenPassAndPlayModal = {
                            onUiTap()
                            preGameVsBots = false
                        },
                        onQuickBlitz = onQuickBlitz,
                        onTwoPlayerDuel = onTwoPlayerDuel,
                        onPlaySaapSidhi = onPlaySaapSidhi,
                        onCustomMatch = onCustomMatch,
                        onClaimDailyBonus = onClaimDailyBonus,
                        onOpenSpinTab = {
                            onUiTap()
                            activeTab = HubTab.SPIN
                        },
                        onOpenInventoryTab = {
                            onUiTap()
                            activeTab = HubTab.INVENTORY
                        },
                        onOpenRules = onOpenRules
                    )

                    HubTab.SPIN -> SpinWheelScreen(
                        preferences = preferences,
                        onSpinComplete = onPerformSpin,
                        onUiTap = onUiTap
                    )

                    HubTab.INVENTORY -> InventoryScreen(
                        preferences = preferences,
                        onSelectOrUnlockToken = onSelectOrUnlockToken,
                        onSelectBoardTheme = onSelectBoardTheme
                    )

                    HubTab.PROFILE -> ProfileStatsTab(
                        preferences = preferences,
                        onOpenRules = onOpenRules,
                        onOpenSettings = onOpenSettings,
                        onOpenInventory = {
                            onUiTap()
                            activeTab = HubTab.INVENTORY
                        }
                    )
                }
            }
        }
    }

    preGameVsBots?.let { vsBots ->
        MatchPreGameDialog(
            title = if (vsBots) "VS COMPUTER" else "PASS N PLAY",
            preferences = preferences,
            onSelectOrUnlockToken = onSelectOrUnlockToken,
            onSelectBoardTheme = onSelectBoardTheme,
            onOpenRules = onOpenRules,
            onDismiss = {
                onUiTap()
                preGameVsBots = null
            },
            onStartMatch = { variant, playerCount ->
                onUiTap()
                preGameVsBots = null
                onStartConfiguredMatch(vsBots, variant, playerCount)
            }
        )
    }
}

@Composable
private fun LobbyTopBar(
    preferences: UserPreferences,
    onProfileClick: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Surface(
        color = Color(0xFF072057).copy(alpha = 0.94f),
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .border(1.dp, BrassGold.copy(alpha = 0.5f), RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)),
        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Avatar + Level Star Badge (Screenshot 5)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onProfileClick)
                    .padding(end = 4.dp)
                    .testTag("top_profile_badge")
            ) {
                Box(contentAlignment = Alignment.BottomStart) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF154EC1))
                            .border(1.5.dp, BrassGold, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Player profile",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(BrassGold)
                            .border(1.dp, Color(0xFF4A2800), CircleShape)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "★${preferences.playerLevel}",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextOnGold
                        )
                    }
                }
            }

            // Diamonds & Gold Coins Pills
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CurrencyPill(
                    icon = Icons.Rounded.Diamond,
                    iconTint = Color(0xFF40C4FF),
                    value = preferences.diamonds.toString(),
                    contentDescription = "Diamonds"
                )
                CurrencyPill(
                    icon = Icons.Rounded.MonetizationOn,
                    iconTint = BrassGold,
                    value = preferences.coins.toString(),
                    contentDescription = "Gold coins"
                )
            }

            // Audio & Settings Controls
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleMusic,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("home_music_toggle")
                ) {
                    Icon(
                        imageVector = if (preferences.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                        contentDescription = "Toggle background music",
                        tint = if (preferences.musicEnabled) BrassGold else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("home_sound_toggle")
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
                        .size(36.dp)
                        .testTag("home_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Board themes and settings",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrencyPill(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    contentDescription: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF041234))
            .border(1.dp, BrassGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
    }
}

@Composable
private fun HomeLobbyContent(
    preferences: UserPreferences,
    onOpenVsComputerModal: () -> Unit,
    onOpenPassAndPlayModal: () -> Unit,
    onQuickBlitz: () -> Unit,
    onTwoPlayerDuel: () -> Unit,
    onPlaySaapSidhi: () -> Unit,
    onCustomMatch: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onOpenSpinTab: () -> Unit,
    onOpenInventoryTab: () -> Unit,
    onOpenRules: () -> Unit
) {
    val currentEpochDay = System.currentTimeMillis() / 86_400_000L
    val canClaimBonus = preferences.canClaimDailyBonus(currentEpochDay)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Centerpiece Play Store Crown L-U-D-O Emblem
            RoshanLudoLogoEmblem()

            // Top Row: 3 Play Store Golden Glossy Cards (Screenshot 5 top row)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoldHighlightModeTile(
                    title = "QUICK LUDO",
                    badgeText = "PLAY NOW",
                    icon = Icons.Rounded.Bolt,
                    iconBg = Color(0xFF0D47A1),
                    testTag = "quick_blitz_button",
                    onClick = onQuickBlitz,
                    modifier = Modifier.weight(1f)
                )
                GoldHighlightModeTile(
                    title = "CUSTOM",
                    badgeText = null,
                    icon = Icons.Rounded.Tune,
                    iconBg = Color(0xFF0D47A1),
                    testTag = "custom_match_button",
                    onClick = onCustomMatch,
                    modifier = Modifier.weight(1f)
                )
                GoldHighlightModeTile(
                    title = "2P DUEL",
                    badgeText = null,
                    icon = Icons.Rounded.Star,
                    iconBg = LudoRed,
                    testTag = "two_player_duel_button",
                    onClick = onTwoPlayerDuel,
                    modifier = Modifier.weight(1f)
                )
            }

            // Hero Row: VS COMPUTER | PASS N PLAY (Screenshot 5 middle hero tiles)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlossyGoldTile(
                    title = "VS COMPUTER",
                    subtitle = "Smart AI • 4/2 Goti",
                    icon = Icons.Rounded.SmartToy,
                    gradientColors = listOf(Color(0xFF1F66E5), Color(0xFF0D3A99)),
                    testTag = "play_vs_bots_button",
                    onClick = onOpenVsComputerModal,
                    modifier = Modifier.weight(1f)
                )
                GlossyGoldTile(
                    title = "PASS N PLAY",
                    subtitle = "2-4 Friends Offline",
                    icon = Icons.Rounded.Group,
                    gradientColors = listOf(Color(0xFF1F66E5), Color(0xFF0D3A99)),
                    testTag = "pass_and_play_button",
                    onClick = onOpenPassAndPlayModal,
                    modifier = Modifier.weight(1f)
                )
            }

            // Bottom Action Trio matching Screenshot 5: Daily Bonus | Royal Claim | Saap Sidhi + Spin
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Daily Coins Claim Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF071D4F),
                    modifier = Modifier
                        .weight(1.25f)
                        .border(2.dp, BrassGold, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DAILY BONUS",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = BrassGold
                            )
                            Text(
                                text = "+500 Gold Coins",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Button(
                            onClick = onClaimDailyBonus,
                            enabled = canClaimBonus,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrassGold,
                                contentColor = TextOnGold,
                                disabledContainerColor = Color(0xFF152957),
                                disabledContentColor = TextSecondary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("claim_daily_bonus_button")
                        ) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (canClaimBonus) "CLAIM" else "DONE",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Saap Sidhi Icon Badge (Screenshot 5 bottom-right badge)
                Column(
                    modifier = Modifier
                        .weight(0.75f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF1967D2), Color(0xFF08235C))))
                        .border(2.dp, BrassGold, RoundedCornerShape(16.dp))
                        .clickable(onClick = onPlaySaapSidhi)
                        .padding(vertical = 8.dp, horizontal = 6.dp)
                        .testTag("saap_sidhi_button"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(LudoGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Stairs, contentDescription = "Saap Sidhi", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "SAAP SIDHI",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }

            // Bottom Utility Shortcuts: Spin Wheel | Goti & Themes | How to Play
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF08235C),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.5.dp, BrassGold, RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenSpinTab)
                        .testTag("home_spin_shortcut")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Casino, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("SPIN", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = BrassGold)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF08235C),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, BrassGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenInventoryTab)
                        .testTag("home_goti_skins_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("GOTI SKINS", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF08235C),
                    modifier = Modifier
                        .weight(0.9f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, BrassGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenRules)
                        .testTag("home_rules_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("RULES", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun GoldHighlightModeTile(
    title: String,
    badgeText: String?,
    icon: ImageVector,
    iconBg: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = if (badgeText != null) 8.dp else 0.dp)
                .height(84.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFF59E0B))))
                .border(2.dp, Color(0xFFFFF59D), RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 6.dp, vertical = 8.dp)
                .testTag(testTag),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(iconBg)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1F1400),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .clip(RoundedCornerShape(6.dp))
                    .background(LudoRed)
                    .border(1.dp, Color.White, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun GlossyGoldTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .height(106.dp)
            .clip(shape)
            .background(Brush.verticalGradient(gradientColors))
            .border(2.5.dp, BrassGold, shape)
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(BrassGold),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = TextOnGold, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LobbyBottomNavBar(
    activeTab: HubTab,
    onSelectTab: (HubTab) -> Unit
) {
    Surface(
        color = Color(0xFF061B4A),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .border(1.dp, BrassGold.copy(alpha = 0.45f), RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HubTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) Color(0xFF174BB8) else Color.Transparent)
                        .border(
                            width = if (selected) 1.5.dp else 0.dp,
                            color = if (selected) BrassGold else Color.Transparent,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 8.dp)
                        .testTag("tab_${tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (selected) BrassGold else Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (selected) BrassGold else Color.White.copy(alpha = 0.78f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStatsTab(
    preferences: UserPreferences,
    onOpenRules: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenInventory: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "PLAYER PROFILE",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = BrassGold
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF071D4F),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, BrassGold.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(BrassGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = TextOnGold, modifier = Modifier.size(30.dp))
                        }
                        Column {
                            Text("Roshan", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                "Level ${preferences.playerLevel} • ${preferences.matchesWon} Wins / ${preferences.matchesPlayed} Matches",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrassGold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatTile("COINS", "${preferences.coins}", Modifier.weight(1f))
                        StatTile("DIAMONDS", "${preferences.diamonds}", Modifier.weight(1f))
                        StatTile("SKINS", "${preferences.unlockedTokenStyles.size}/${TokenStyle.entries.size}", Modifier.weight(1f))
                    }
                }
            }

            Button(
                onClick = onOpenInventory,
                colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = TextOnGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Customize Goti & Board Theme", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onOpenSettings,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF154EC1), contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Audio & Match Rules Settings", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onOpenRules,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A2E7A), contentColor = BrassGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Official Ludo & Saap Sidhi Rules", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0A2E7A))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = BrassGold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
    }
}
