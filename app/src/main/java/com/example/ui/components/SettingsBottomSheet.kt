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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.ui.theme.BrassGold
import com.example.ui.theme.IvoryBoard
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WoodFrameOuter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    preferences: UserPreferences,
    onSelectBoardTheme: (BoardTheme) -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleTripleSix: (Boolean) -> Unit,
    onToggleSafeStars: (Boolean) -> Unit,
    onToggleAutoMove: (Boolean) -> Unit,
    onResetStats: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Board & Preferences",
                style = MaterialTheme.typography.headlineMedium,
                color = BrassGold
            )

            // Board Theme Picker
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Board Theme",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BoardTheme.entries.forEach { theme ->
                        val selected = preferences.boardTheme == theme
                        val previewColors = when (theme) {
                            BoardTheme.ROYAL_WOOD -> WoodFrameOuter to IvoryBoard
                            BoardTheme.EMERALD_CLUB -> Color(0xFF0E3A2C) to Color(0xFFF3FAF5)
                            BoardTheme.MIDNIGHT_NEON -> Color(0xFF38BDF8) to Color(0xFF1B233C)
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MidnightElevated else MidnightCard,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) BrassGold else MidnightElevated,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectBoardTheme(theme) }
                                .testTag("theme_option_${theme.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(previewColors.first)
                                            .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(previewColors.second)
                                            .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                                    )
                                }
                                Text(
                                    text = theme.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) BrassGold else TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Audio & Haptics
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MidnightCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SettingsSwitchRow(
                        title = "Theme Music",
                        subtitle = "Upbeat Ludo melody loop on app launch",
                        checked = preferences.musicEnabled,
                        onCheckedChange = { onToggleMusic() },
                        testTag = "settings_music_switch"
                    )
                    SettingsSwitchRow(
                        title = "Sound Effects",
                        subtitle = "Dice rolls, hops, captures, and chimes",
                        checked = preferences.soundEnabled,
                        onCheckedChange = { onToggleSound() },
                        testTag = "settings_sound_switch"
                    )
                    SettingsSwitchRow(
                        title = "Vibration Feedback",
                        subtitle = "Haptic pulse on rolls and captures",
                        checked = preferences.hapticsEnabled,
                        onCheckedChange = { onToggleHaptics() },
                        testTag = "settings_haptics_switch"
                    )
                    SettingsSwitchRow(
                        title = "Triple-6 Forfeits Turn",
                        subtitle = "Three consecutive 6s pass the turn",
                        checked = preferences.tripleSixForfeit,
                        onCheckedChange = onToggleTripleSix,
                        testTag = "settings_triple_six_switch"
                    )
                    SettingsSwitchRow(
                        title = "Safe Star Tiles",
                        subtitle = "Star tiles protect tokens from capture",
                        checked = preferences.safeStarsEnabled,
                        onCheckedChange = onToggleSafeStars,
                        testTag = "settings_safe_stars_switch"
                    )
                    SettingsSwitchRow(
                        title = "Auto-Move Single Option",
                        subtitle = "Move automatically if only one token can move",
                        checked = preferences.autoMoveSingleOption,
                        onCheckedChange = onToggleAutoMove,
                        testTag = "settings_auto_move_switch"
                    )
                }
            }

            // Career Stats Reset
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Tabletop Record",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${preferences.matchesPlayed} played • ${preferences.matchesWon} wins",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                OutlinedButton(
                    onClick = onResetStats,
                    enabled = preferences.matchesPlayed > 0 || preferences.matchesWon > 0,
                    modifier = Modifier.testTag("settings_reset_stats")
                ) {
                    Text("Reset Stats")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextOnGold,
                checkedTrackColor = BrassGold
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
